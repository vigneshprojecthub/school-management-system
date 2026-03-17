package com.schoolerp.service;

import com.schoolerp.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    private static final String TEST_SECRET =
            "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(tokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(tokenProvider, "expirationMinutes", 15L);
    }

    @Test
    void generateToken_thenValidate_succeeds() {
        String token = tokenProvider.generateToken("admin@school.com", List.of("ADMIN"), 1L);
        assertNotNull(token);
        assertTrue(tokenProvider.validateToken(token));
    }

    @Test
    void extractEmail_fromValidToken_returnsCorrectEmail() {
        String token = tokenProvider.generateToken("teacher@school.com", List.of("TEACHER"), 2L);
        assertEquals("teacher@school.com", tokenProvider.getEmailFromToken(token));
    }

    @Test
    void extractUserId_fromValidToken_returnsCorrectId() {
        String token = tokenProvider.generateToken("student@school.com", List.of("STUDENT"), 42L);
        assertEquals(42L, tokenProvider.getUserIdFromToken(token));
    }

    @Test
    void extractRoles_fromValidToken_returnsCorrectRoles() {
        List<String> roles = List.of("ADMIN", "TRUST");
        String token = tokenProvider.generateToken("trust@school.com", roles, 3L);
        List<String> extracted = tokenProvider.getRolesFromToken(token);
        assertTrue(extracted.containsAll(roles));
    }

    @Test
    void validateToken_withInvalidToken_returnsFalse() {
        assertFalse(tokenProvider.validateToken("this.is.not.a.valid.jwt"));
    }

    @Test
    void validateToken_withTamperedToken_returnsFalse() {
        String token = tokenProvider.generateToken("admin@school.com", List.of("ADMIN"), 1L);
        String tampered = token.substring(0, token.length() - 10) + "tampered12";
        assertFalse(tokenProvider.validateToken(tampered));
    }

    @Test
    void validateToken_withNullToken_returnsFalse() {
        assertFalse(tokenProvider.validateToken(null));
    }
}
