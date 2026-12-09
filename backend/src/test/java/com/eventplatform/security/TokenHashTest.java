package com.eventplatform.security;
import org.junit.jupiter.api.Test;
import java.security.MessageDigest;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;
class TokenHashTest {
 @Test void sha256ProducesFixedLengthHexDigest() throws Exception {
  String value=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest("sample".getBytes()));
  assertEquals(64,value.length());assertNotEquals("sample",value);
 }
}
