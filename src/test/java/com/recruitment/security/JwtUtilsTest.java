package com.recruitment.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    private static final String TEST_SECRET_HEX = "9a67a8b6528eef6412fca6b864a781cdcf2093ea6f0e340dbcf7654a32b6fa81";

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils(TEST_SECRET_HEX);
    }

    @Test
    void generateToken_and_getEmailFromToken() {
        String token = jwtUtils.generateToken("test@example.com", "CANDIDATE");
        assertNotNull(token);
        assertEquals("test@example.com", jwtUtils.getEmailFromToken(token));
    }

    @Test
    void getRoleFromToken() {
        String token = jwtUtils.generateToken("test@example.com", "RECRUITER");
        assertEquals("RECRUITER", jwtUtils.getRoleFromToken(token));
    }

    @Test
    void getRoleFromToken_returnsAdministrator() {
        String token = jwtUtils.generateToken("admin@example.com", "ADMINISTRATOR");
        assertEquals("ADMINISTRATOR", jwtUtils.getRoleFromToken(token));
    }

    @Test
    void validateToken_validToken_returnsTrue() {
        String email = "user@example.com";
        String token = jwtUtils.generateToken(email, "CANDIDATE");
        assertTrue(jwtUtils.validateToken(token, email));
    }

    @Test
    void validateToken_wrongEmail_returnsFalse() {
        String token = jwtUtils.generateToken("user@example.com", "CANDIDATE");
        assertFalse(jwtUtils.validateToken(token, "wrong@example.com"));
    }

    @Test
    void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtUtils.validateToken("invalid-token-here", "user@example.com"));
    }

    @Test
    void isTokenExpired_freshToken_returnsFalse() {
        String token = jwtUtils.generateToken("user@example.com", "CANDIDATE");
        assertFalse(jwtUtils.isTokenExpired(token));
    }
}
