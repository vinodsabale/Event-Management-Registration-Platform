package com.eventplatform.security;
import jakarta.servlet.*; import jakarta.servlet.http.*;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.JwtException;
import java.io.IOException;
import java.time.Instant;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
 private final JwtService jwt; private final OrganizationUserDetailsService users; private final RevokedTokenRepository revoked;
 public JwtAuthenticationFilter(JwtService jwt,OrganizationUserDetailsService users,RevokedTokenRepository revoked){this.jwt=jwt;this.users=users;this.revoked=revoked;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String h=req.getHeader(HttpHeaders.AUTHORIZATION);
  if(h!=null&&h.startsWith("Bearer ")){String token=h.substring(7);try{
   var claims=jwt.parse(token); String jti=claims.getId();
   if(jti==null||revoked.existsById(jti)||claims.getExpiration().toInstant().isBefore(Instant.now())) throw new JwtException("Token revoked or expired");
   if(SecurityContextHolder.getContext().getAuthentication()==null){UserDetails u=users.loadUserByUsername(claims.getSubject()); if(!u.isEnabled()) throw new JwtException("Account disabled");
    var a=new UsernamePasswordAuthenticationToken(u,null,u.getAuthorities()); a.setDetails(new WebAuthenticationDetailsSource().buildDetails(req)); SecurityContextHolder.getContext().setAuthentication(a);}
  }catch(Exception ex){SecurityContextHolder.clearContext();}}
  chain.doFilter(req,res);
 }
}
