package com.pricing.ingestion.auth;

import com.pricing.auth.provider.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtTokenProvider Tests")
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        // Set test values using reflection
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "mySecretKeyThatIsLongEnoughForHMACSHA256AlgorithmRequirements");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 3600000L);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshTokenExpirationMs", 86400000L);
    }

    @Test
    @DisplayName("Should generate access token with correct claims")
    void testGenerateAccessToken() {
        String token = jwtTokenProvider.generateAccessToken("testuser", "123", "ANALYST");

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    @DisplayName("Should extract username from token")
    void testExtractUsername() {
        String username = "testuser";
        String token = jwtTokenProvider.generateAccessToken(username, "123", "ANALYST");

        String extractedUsername = jwtTokenProvider.extractUsername(token);
        assertEquals(username, extractedUsername);
    }

    @Test
    @DisplayName("Should extract userId from token")
    void testExtractUserId() {
        String userId = "456";
        String token = jwtTokenProvider.generateAccessToken("testuser", userId, "ANALYST");

        String extractedUserId = jwtTokenProvider.extractUserId(token);
        assertEquals(userId, extractedUserId);
    }

    @Test
    @DisplayName("Should extract role from token")
    void testExtractRole() {
        String token = jwtTokenProvider.generateAccessToken("testuser", "123", "ADMIN");

        String extractedRole = jwtTokenProvider.extractRole(token);
        assertEquals("ADMIN", extractedRole);
    }

    @Test
    @DisplayName("Should validate valid token")
    void testValidateValidToken() {
        String token = jwtTokenProvider.generateAccessToken("testuser", "123", "ANALYST");

        boolean isValid = jwtTokenProvider.validateToken(token);
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should reject invalid token")
    void testValidateInvalidToken() {
        String invalidToken = "invalid.token.here";

        boolean isValid = jwtTokenProvider.validateToken(invalidToken);
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should reject empty token")
    void testValidateEmptyToken() {
        boolean isValid = jwtTokenProvider.validateToken("");

        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should generate refresh token")
    void testGenerateRefreshToken() {
        String token = jwtTokenProvider.generateRefreshToken("testuser");

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ANALYST", "ADMIN"})
    @DisplayName("Should handle different user roles")
    void testDifferentRoles(String role) {
        String token = jwtTokenProvider.generateAccessToken("testuser", "123", role);
        String extractedRole = jwtTokenProvider.extractRole(token);

        assertEquals(role, extractedRole);
    }

    @Test
    @DisplayName("Should return expiration time")
    void testGetExpirationTime() {
        long expirationTime = jwtTokenProvider.getExpirationTime();

        assertEquals(3600000L, expirationTime);
    }

    @Test
    @DisplayName("Should detect expired token")
    void testIsTokenExpired() {
        // Create a token that would be considered expired
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "mySecretKeyThatIsLongEnoughForHMACSHA256AlgorithmRequirements");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 1L); // Very short expiration
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshTokenExpirationMs", 86400000L);

        String token = jwtTokenProvider.generateAccessToken("testuser", "123", "ANALYST");

        try {
            Thread.sleep(10); // Wait for token to expire
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        boolean isExpired = jwtTokenProvider.isTokenExpired(token);
        assertTrue(isExpired);
    }

    @Test
    @DisplayName("Should extract claims from valid token")
    void testExtractMultipleClaims() {
        String token = jwtTokenProvider.generateAccessToken("john_doe", "999", "ANALYST");

        assertEquals("john_doe", jwtTokenProvider.extractUsername(token));
        assertEquals("999", jwtTokenProvider.extractUserId(token));
        assertEquals("ANALYST", jwtTokenProvider.extractRole(token));
    }
}
