package com.eventplatform.security;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ActionTokenRepository extends JpaRepository<ActionToken,Long>{
 Optional<ActionToken> findByTokenHashAndType(String hash,ActionToken.Type type);
 void deleteByOrganizationIdAndType(Long organizationId,ActionToken.Type type);
}
