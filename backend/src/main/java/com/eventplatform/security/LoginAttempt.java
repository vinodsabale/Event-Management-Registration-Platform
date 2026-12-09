package com.eventplatform.security;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="login_attempts")
public class LoginAttempt {
 @Id @Column(length=190) private String email;
 @Column(nullable=false) private int failures=0;
 private Instant blockedUntil;
 protected LoginAttempt(){}
 public LoginAttempt(String email){this.email=email;}
 public int getFailures(){return failures;} public Instant getBlockedUntil(){return blockedUntil;}
 public void failed(Instant now,int max, long lockMinutes){failures++; if(failures>=max) blockedUntil=now.plusSeconds(lockMinutes*60);}
 public void success(){failures=0;blockedUntil=null;}
}
