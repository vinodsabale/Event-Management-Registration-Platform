package com.eventplatform.auth.dto;
import com.eventplatform.organization.OrganizationRole;
public record AuthResponse(String accessToken,String tokenType,long expiresInMs,String refreshToken,long refreshExpiresInMs,OrganizationProfile organization,String message){
 public record OrganizationProfile(Long id,String name,String email,String phone,String logoUrl,String description,OrganizationRole role,boolean emailVerified){}
}
