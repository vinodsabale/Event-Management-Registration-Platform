package com.eventplatform.security;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
public interface ActiveAccessTokenRepository extends JpaRepository<ActiveAccessToken,String>{List<ActiveAccessToken> findAllByOrganizationIdAndRevokedFalse(Long organizationId);}
