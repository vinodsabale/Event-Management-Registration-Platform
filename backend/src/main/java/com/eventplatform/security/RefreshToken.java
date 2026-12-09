package com.eventplatform.security;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="refresh_tokens", indexes=@Index(name="idx_refresh_org",columnList="organization_id"))
public class RefreshToken {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="organization_id",nullable=false) private Long organizationId;
 @Column(name="token_hash",nullable=false,unique=true,length=64) private String tokenHash;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(nullable=false) private boolean revoked=false;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 protected RefreshToken(){}
 public RefreshToken(Long org,String hash,Instant exp){organizationId=org;tokenHash=hash;expiresAt=exp;}
 public Long getId(){return id;} public Long getOrganizationId(){return organizationId;} public String getTokenHash(){return tokenHash;}
 public Instant getExpiresAt(){return expiresAt;} public boolean isRevoked(){return revoked;} public void setRevoked(boolean v){revoked=v;}
}
