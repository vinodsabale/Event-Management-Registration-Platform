package com.eventplatform.security;
import com.eventplatform.organization.Organization;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Service
public class JwtService {
 private final SecretKey key; private final long expirationMs;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms:900000}") long expirationMs){
  byte[] b=secret.getBytes(StandardCharsets.UTF_8); if(b.length<32) throw new IllegalArgumentException("JWT_SECRET must contain at least 32 UTF-8 bytes");
  key=Keys.hmacShaKeyFor(b); this.expirationMs=expirationMs;
 }
 public String generateToken(Organization o){Date now=new Date(); return Jwts.builder().id(UUID.randomUUID().toString()).subject(o.getEmail()).claim("organizationId",o.getId()).claim("role",o.getRole().name()).issuedAt(now).expiration(new Date(now.getTime()+expirationMs)).signWith(key).compact();}
 public Claims parse(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();}
 public String extractSubject(String token){return parse(token).getSubject();}
 public String extractJti(String token){return parse(token).getId();}
 public Instant extractExpiry(String token){return parse(token).getExpiration().toInstant();}
 public long getExpirationMs(){return expirationMs;}
}
