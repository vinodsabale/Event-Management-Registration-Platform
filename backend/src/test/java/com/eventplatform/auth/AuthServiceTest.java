package com.eventplatform.auth;
import com.eventplatform.auth.dto.RegisterRequest;
import com.eventplatform.organization.*;
import com.eventplatform.security.*;
import com.eventplatform.storage.LogoStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AuthServiceTest {
 @Test void registrationStoresNormalizedEmailHashedPasswordAndUnverifiedState() throws Exception {
  OrganizationRepository orgs=mock(OrganizationRepository.class);PasswordEncoder encoder=mock(PasswordEncoder.class);
  AuthenticationManager manager=mock(AuthenticationManager.class);JwtService jwt=mock(JwtService.class);LogoStorageService logos=mock(LogoStorageService.class);
  RefreshTokenRepository refresh=mock(RefreshTokenRepository.class);RevokedTokenRepository revoked=mock(RevokedTokenRepository.class);
  ActionTokenRepository actions=mock(ActionTokenRepository.class);LoginAttemptRepository attempts=mock(LoginAttemptRepository.class);ActiveAccessTokenRepository active=mock(ActiveAccessTokenRepository.class);EmailService mail=mock(EmailService.class);
  AuthService service=new AuthService(orgs,encoder,manager,jwt,logos,refresh,revoked,actions,attempts,active,mail,14,30,5,15,"http://localhost:5173");
  AtomicReference<Organization> saved=new AtomicReference<>();when(orgs.existsByEmailIgnoreCase("org@example.com")).thenReturn(false);
  when(encoder.encode("StrongPass123!")).thenReturn("bcrypt");when(orgs.save(any())).thenAnswer(i->{Organization o=i.getArgument(0);saved.set(o);return o;});
  var response=service.register(new RegisterRequest(" Example Org ","ORG@example.com","9876543210","StrongPass123!","About us"),null);
  assertNull(response.accessToken());assertEquals("org@example.com",response.organization().email());assertFalse(response.organization().emailVerified());
  assertEquals("bcrypt",saved.get().getPasswordHash());assertEquals(OrganizationRole.ORGANIZER,saved.get().getRole());verify(mail).send(eq("org@example.com"),contains("Verify"),contains("verify-email"));
 }
}
