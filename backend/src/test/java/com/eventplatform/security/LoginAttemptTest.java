package com.eventplatform.security;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
class LoginAttemptTest {
 @Test void locksAfterConfiguredFailuresAndCanBeReset(){LoginAttempt a=new LoginAttempt("user@example.com");Instant now=Instant.parse("2026-12-08T10:00:00Z");
  for(int i=0;i<5;i++)a.failed(now,5,15);
  assertNotNull(a.getBlockedUntil());assertEquals(now.plusSeconds(900),a.getBlockedUntil());
  a.success();assertEquals(0,a.getFailures());assertNull(a.getBlockedUntil());
 }
}
