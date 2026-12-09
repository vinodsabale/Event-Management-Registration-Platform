package com.eventplatform.security;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long>{
 Optional<RefreshToken> findByTokenHash(String hash);
 void deleteByOrganizationId(Long organizationId);
}
