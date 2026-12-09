package com.eventplatform.security;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="active_access_tokens",indexes=@Index(name="idx_access_org",columnList="organization_id"))
public class ActiveAccessToken {
 @Id @Column(length=36) private String jti;
 @Column(name="organization_id",nullable=false) private Long organizationId;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(nullable=false) private boolean revoked=false;
 protected ActiveAccessToken(){}
 public ActiveAccessToken(String jti,Long organizationId,Instant expiresAt){this.jti=jti;this.organizationId=organizationId;this.expiresAt=expiresAt;}
 public String getJti(){return jti;}public Long getOrganizationId(){return organizationId;}public Instant getExpiresAt(){return expiresAt;}public boolean isRevoked(){return revoked;}public void setRevoked(boolean v){revoked=v;}
}
