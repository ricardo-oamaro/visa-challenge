package com.challenge.visa.service;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private final String secret = "0123456789abcdef0123456789abcdef"; // 32 bytes for HS256
    private final long expirationMinutes = 1; // 1 minute

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(secret, expirationMinutes);
    }

    @Test
    void generateToken_and_extractUsername_shouldWork() {
        String username = "testuser";
        String token = jwtService.generateToken(username, Map.of("role", "USER"));

        assertNotNull(token);
        assertEquals(username, jwtService.extractUsername(token));
    }

    @Test
    void isValid_shouldReturnTrueForValidToken() {
        String username = "testuser";
        String token = jwtService.generateToken(username, Map.of());

        assertTrue(jwtService.isValid(token, username));
    }

    @Test
    void isValid_shouldReturnFalseForInvalidUsername() {
        String token = jwtService.generateToken("user1", Map.of());

        assertFalse(jwtService.isValid(token, "user2"));
    }

    @Test
    void isValid_shouldReturnFalseForMalformedToken() {
        assertFalse(jwtService.isValid("not.a.jwt.token", "user"));
    }

    @Test
    void extractUsername_shouldThrowForMalformedToken() {
        assertThrows(JwtException.class, () -> jwtService.extractUsername("bad.token"));
    }

}