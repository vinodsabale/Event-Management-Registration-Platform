package com.eventplatform.security;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="action_tokens",indexes=@Index(name="idx_action_org_type",columnList="organization_id,token_type"))
public class ActionToken {
 public enum Type { EMAIL_VERIFY, PASSWORD_RESET }
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="organization_id",nullable=false) private Long organizationId;
 @Enumerated(EnumType.STRING) @Column(name="token_type",nullable=false,length=30) private Type type;
 @Column(name="token_hash",nullable=false,unique=true,length=64) private String tokenHash;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(nullable=false) private boolean used=false;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 protected ActionToken(){}
 public ActionToken(Long org,Type type,String hash,Instant exp){organizationId=org;this.type=type;tokenHash=hash;expiresAt=exp;}
 public Long getOrganizationId(){return organizationId;} public Type getType(){return type;} public String getTokenHash(){return tokenHash;} public Instant getExpiresAt(){return expiresAt;} public boolean isUsed(){return used;} public void setUsed(boolean v){used=v;}
}
