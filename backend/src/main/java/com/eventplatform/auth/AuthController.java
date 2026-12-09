package com.eventplatform.auth;
import com.eventplatform.auth.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.*;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;import java.util.Map;
@RestController @RequestMapping("/api/v1")
public class AuthController {
 private final AuthService service;
 public AuthController(AuthService service)
 {
	 this.service=service;
}
 @PostMapping(value="/auth/register",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ResponseEntity<AuthResponse> register(@Valid @RequestPart("data") RegisterRequest data,@RequestPart(value="logo",required=false) MultipartFile logo)throws IOException
 {
	 return ResponseEntity.status(201).body(service.register(data,logo));
}
 @PostMapping("/auth/login") 
 public AuthResponse login(@Valid @RequestBody LoginRequest r){
	 return service.login(r);
	 
 }
 @PostMapping("/auth/refresh")
 public AuthResponse refresh(@Valid @RequestBody TokenRequest r){
	 return service.refresh(r.refreshToken());
	 
 }
 @PostMapping("/auth/logout") 
 public ResponseEntity<MessageResponse> logout(@RequestHeader(value=HttpHeaders.AUTHORIZATION,required=false) String auth,@RequestBody(required=false) TokenRequest body){
  String access=auth!=null&&auth.startsWith("Bearer ")?auth.substring(7):null;service.logout(access,body==null?null:body.refreshToken());
  return ResponseEntity.ok(new MessageResponse("Logged out. Tokens have been revoked."));
 }
 @PostMapping("/auth/verify-email") 
 public MessageResponse verify(@RequestBody Map<String,String> b){
	 service.verifyEmail(b.getOrDefault("token",""));
	 return new MessageResponse("Email verified. You can now sign in.");
	 
 }
 @PostMapping("/auth/resend-verification")
 public MessageResponse resend(@Valid @RequestBody EmailRequest r){
	 service.resendVerification(r.email());
	 return new MessageResponse("If the account requires verification, an email has been sent.");
	 
 }
 @PostMapping("/auth/forgot-password")
 public MessageResponse forgot(@Valid @RequestBody EmailRequest r){
	 service.forgotPassword(r.email());
	 return new MessageResponse("If the account exists, password reset instructions have been sent.");
}
 @PostMapping("/auth/reset-password")
 public MessageResponse reset(@Valid @RequestBody ResetPasswordRequest r){
	 service.resetPassword(r);
	 return new MessageResponse("Password updated. Please sign in again.");
}
 @GetMapping("/organizations/me")
 public AuthResponse.OrganizationProfile me(Authentication a){
	 return service.getProfile(a.getName());
}
 @PutMapping("/organizations/me") 
 public AuthResponse.OrganizationProfile update(Authentication a,@Valid @RequestBody UpdateProfileRequest r){
	 return service.updateProfile(a.getName(),r);
	 
 }
 @PostMapping(value="/organizations/me/logo",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) 
 public AuthResponse.OrganizationProfile updateLogo(Authentication a,@RequestPart("logo") MultipartFile logo)
		 throws IOException{return service.updateLogo(a.getName(),logo);
}
}
