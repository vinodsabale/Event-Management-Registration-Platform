package com.eventplatform.auth;

import com.eventplatform.auth.dto.*;
import com.eventplatform.organization.*;
import com.eventplatform.security.*;
import com.eventplatform.storage.LogoStorageService;
import com.eventplatform.common.RateLimitException;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;

@Service
public class AuthService {

    private final OrganizationRepository organizations;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authentication;
    private final JwtService jwt;
    private final LogoStorageService logos;
    private final RefreshTokenRepository refreshTokens;
    private final RevokedTokenRepository revoked;
    private final ActionTokenRepository actionTokens;
    private final LoginAttemptRepository attempts;
    private final ActiveAccessTokenRepository activeAccessTokens;
    private final EmailService email;
    private final long refreshDays;
    private final long actionMinutes;
    private final int maxFailures;
    private final long lockMinutes;
    private final String frontendUrl;

    public AuthService(
            OrganizationRepository organizations,
            PasswordEncoder passwords,
            AuthenticationManager authentication,
            JwtService jwt,
            LogoStorageService logos,
            RefreshTokenRepository refreshTokens,
            RevokedTokenRepository revoked,
            ActionTokenRepository actionTokens,
            LoginAttemptRepository attempts,
            ActiveAccessTokenRepository activeAccessTokens,
            EmailService email,
            @Value("${app.jwt.refresh-expiration-days:14}") long refreshDays,
            @Value("${app.security.action-token-minutes:30}") long actionMinutes,
            @Value("${app.security.max-login-failures:5}") int maxFailures,
            @Value("${app.security.login-lock-minutes:15}") long lockMinutes,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl
    ) {
        this.organizations = organizations;
        this.passwords = passwords;
        this.authentication = authentication;
        this.jwt = jwt;
        this.logos = logos;
        this.refreshTokens = refreshTokens;
        this.revoked = revoked;
        this.actionTokens = actionTokens;
        this.attempts = attempts;
        this.activeAccessTokens = activeAccessTokens;
        this.email = email;
        this.refreshDays = refreshDays;
        this.actionMinutes = actionMinutes;
        this.maxFailures = maxFailures;
        this.lockMinutes = lockMinutes;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public AuthResponse register(RegisterRequest r, MultipartFile logo) throws IOException {
        String emailAddress = normal(r.email());

        if (organizations.existsByEmailIgnoreCase(emailAddress)) {
            throw new IllegalArgumentException("An organization with this email already exists");
        }

        Organization o = new Organization();
        o.setName(r.organizationName().trim());
        o.setEmail(emailAddress);
        o.setPhone(r.phone().trim());
        o.setPasswordHash(passwords.encode(r.password()));
        o.setDescription(r.description() == null ? null : r.description().trim());

        if (logo != null && !logo.isEmpty()) {
            o.setLogoUrl(logos.store(logo));
        }

        o.setRole(OrganizationRole.ORGANIZER);
        o.setActive(true);
        o.setEmailVerified(false);

        o = organizations.save(o);

        String raw = createActionToken(o, ActionToken.Type.EMAIL_VERIFY);

        email.send(
                o.getEmail(),
                "Verify your Evently account",
                "Verify your email using this link: "
                        + frontendUrl
                        + "/verify-email?token="
                        + raw
                        + "\nThis link expires in "
                        + actionMinutes
                        + " minutes."
        );

        return new AuthResponse(
                null,
                "Bearer",
                0,
                null,
                0,
                toProfile(o),
                "Registration successful. Check your email to verify your account before signing in."
        );
    }

    @Transactional
    public void verifyEmail(String raw) {
        ActionToken t = validAction(raw, ActionToken.Type.EMAIL_VERIFY);

        Organization o = organizations.findById(t.getOrganizationId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification link"));

        o.setEmailVerified(true);
        t.setUsed(true);

        organizations.save(o);
        actionTokens.save(t);
    }

    @Transactional
    public void resendVerification(String rawEmail) {
        organizations.findByEmailIgnoreCase(normal(rawEmail))
                .filter(o -> !o.isEmailVerified())
                .ifPresent(o -> {
                    actionTokens.deleteByOrganizationIdAndType(
                            o.getId(),
                            ActionToken.Type.EMAIL_VERIFY
                    );

                    String token = createActionToken(
                            o,
                            ActionToken.Type.EMAIL_VERIFY
                    );

                    email.send(
                            o.getEmail(),
                            "Verify your Evently account",
                            "Verify: "
                                    + frontendUrl
                                    + "/verify-email?token="
                                    + token
                    );
                });
    }

    @Transactional
    public AuthResponse login(LoginRequest r) {

        String e = normal(r.email());

        LoginAttempt a = attempts.findById(e)
                .orElseGet(() -> new LoginAttempt(e));

        if (a.getBlockedUntil() != null &&
                a.getBlockedUntil().isAfter(Instant.now())) {
            throw new RateLimitException(
                    "Too many login attempts. Try again later."
            );
        }

        try {
            authentication.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            e,
                            r.password()
                    )
            );
        } catch (Exception ex) {

            if (ex instanceof DisabledException) {
                throw new DisabledException(
                        "Organization account is inactive or email is not verified"
                );
            }

            a.failed(
                    Instant.now(),
                    maxFailures,
                    lockMinutes
            );

            attempts.save(a);

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        a.success();
        attempts.save(a);

        Organization o = organizations.findByEmailIgnoreCase(e)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password"
                        ));

        return issueTokens(o);
    }

    @Transactional
    public AuthResponse refresh(String raw) {

        String hash = sha256(raw);

        RefreshToken old = refreshTokens.findByTokenHash(hash)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid refresh token"
                        ));

        if (old.isRevoked() ||
                old.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException(
                    "Refresh token expired or revoked"
            );
        }

        old.setRevoked(true);
        refreshTokens.save(old);

        Organization o = organizations.findById(
                        old.getOrganizationId()
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid refresh token"
                        ));

        if (!o.isActive() || !o.isEmailVerified()) {
            throw new DisabledException(
                    "Account is not active"
            );
        }

        return issueTokens(o);
    }

    @Transactional
    public void logout(
            String accessToken,
            String refreshToken
    ) {

        if (accessToken != null &&
                !accessToken.isBlank()) {

            Claims c = jwt.parse(accessToken);

            if (c.getId() != null) {
                revoked.save(
                        new RevokedToken(
                                c.getId(),
                                c.getExpiration().toInstant()
                        )
                );
            }
        }

        if (refreshToken != null &&
                !refreshToken.isBlank()) {

            refreshTokens.findByTokenHash(
                    sha256(refreshToken)
            ).ifPresent(t -> {
                t.setRevoked(true);
                refreshTokens.save(t);
            });
        }
    }

    @Transactional
    public void forgotPassword(String rawEmail) {

        organizations.findByEmailIgnoreCase(
                        normal(rawEmail)
                )
                .filter(Organization::isEmailVerified)
                .ifPresent(o -> {

                    actionTokens.deleteByOrganizationIdAndType(
                            o.getId(),
                            ActionToken.Type.PASSWORD_RESET
                    );

                    String token = createActionToken(
                            o,
                            ActionToken.Type.PASSWORD_RESET
                    );

                    email.send(
                            o.getEmail(),
                            "Reset your Evently password",
                            "Reset your password: "
                                    + frontendUrl
                                    + "/reset-password?token="
                                    + token
                                    + "\nThis link expires in "
                                    + actionMinutes
                                    + " minutes."
                    );
                });
    }

    @Transactional
    public void resetPassword(
            ResetPasswordRequest r
    ) {

        ActionToken t = validAction(
                r.token(),
                ActionToken.Type.PASSWORD_RESET
        );

        Organization o = organizations.findById(
                        t.getOrganizationId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid reset link"
                        ));

        o.setPasswordHash(
                passwords.encode(
                        r.newPassword()
                )
        );

        t.setUsed(true);

        organizations.save(o);
        actionTokens.save(t);

        refreshTokens.deleteByOrganizationId(
                o.getId()
        );

        activeAccessTokens
                .findAllByOrganizationIdAndRevokedFalse(
                        o.getId()
                )
                .forEach(a -> {
                    a.setRevoked(true);

                    revoked.save(
                            new RevokedToken(
                                    a.getJti(),
                                    a.getExpiresAt()
                            )
                    );

                    activeAccessTokens.save(a);
                });
    }

    @Transactional
    public void revokeAllSessions(
            Long organizationId
    ) {
        refreshTokens.deleteByOrganizationId(
                organizationId
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse.OrganizationProfile getProfile(
            String e
    ) {
        return organizations.findByEmailIgnoreCase(
                        normal(e)
                )
                .map(this::toProfile)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Organization not found"
                        ));
    }

    @Transactional
    public AuthResponse.OrganizationProfile updateProfile(
            String e,
            UpdateProfileRequest r
    ) {

        Organization o = organizations.findByEmailIgnoreCase(
                        normal(e)
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Organization not found"
                        ));

        o.setName(r.organizationName().trim());
        o.setPhone(r.phone().trim());
        o.setDescription(
                r.description() == null
                        ? null
                        : r.description().trim()
        );

        return toProfile(
                organizations.save(o)
        );
    }

    @Transactional
    public AuthResponse.OrganizationProfile updateLogo(
            String e,
            MultipartFile logo
    ) throws IOException {

        Organization o = organizations.findByEmailIgnoreCase(
                        normal(e)
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Organization not found"
                        ));

        o.setLogoUrl(
                logos.store(logo)
        );

        return toProfile(
                organizations.save(o)
        );
    }

    private AuthResponse issueTokens(
            Organization o
    ) {

        String access = jwt.generateToken(o);

        var claims = jwt.parse(access);

        activeAccessTokens.save(
                new ActiveAccessToken(
                        claims.getId(),
                        o.getId(),
                        claims.getExpiration().toInstant()
                )
        );

        String refresh = randomToken();

        refreshTokens.save(
                new RefreshToken(
                        o.getId(),
                        sha256(refresh),
                        Instant.now().plusSeconds(
                                refreshDays * 86400
                        )
                )
        );

        return new AuthResponse(
                access,
                "Bearer",
                jwt.getExpirationMs(),
                refresh,
                refreshDays * 86400000L,
                toProfile(o),
                null
        );
    }

    private String createActionToken(
            Organization o,
            ActionToken.Type type
    ) {

        String raw = randomToken();

        actionTokens.save(
                new ActionToken(
                        o.getId(),
                        type,
                        sha256(raw),
                        Instant.now().plusSeconds(
                                actionMinutes * 60
                        )
                )
        );

        return raw;
    }

    private ActionToken validAction(
            String raw,
            ActionToken.Type type
    ) {

        ActionToken t = actionTokens
                .findByTokenHashAndType(
                        sha256(raw),
                        type
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid or expired link"
                        ));

        if (t.isUsed() ||
                t.getExpiresAt().isBefore(
                        Instant.now()
                )) {

            throw new IllegalArgumentException(
                    "Invalid or expired link"
            );
        }

        return t;
    }

    private String randomToken() {
        byte[] b = new byte[32];
        new SecureRandom().nextBytes(b);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(b);
    }

    private String sha256(String s) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(
                                    s.getBytes(
                                            StandardCharsets.UTF_8
                                    )
                            )
            );
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private String normal(String e) {
        return e.trim().toLowerCase(Locale.ROOT);
    }

    private AuthResponse.OrganizationProfile toProfile(
            Organization o
    ) {

        return new AuthResponse.OrganizationProfile(
                o.getId(),
                o.getName(),
                o.getEmail(),
                o.getPhone(),
                o.getLogoUrl(),
                o.getDescription(),
                o.getRole(),
                o.isEmailVerified()
        );
    }
}