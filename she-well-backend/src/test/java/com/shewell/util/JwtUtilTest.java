package com.shewell.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(JwtUtil.class, "secret", "test-secret-key-for-jwt-must-be-long-enough-256bits!");
        ReflectionTestUtils.setField(JwtUtil.class, "ttl", 86400000L);
    }

    @Test
    @DisplayName("generateToken returns valid token that can be parsed")
    void generateToken_returnsValidToken() {
        String token = JwtUtil.generateToken(123L);
        assertThat(token).isNotBlank();
        Long parsed = JwtUtil.parseToken(token);
        assertThat(parsed).isEqualTo(123L);
    }

    @Test
    @DisplayName("parseToken returns null for invalid token")
    void parseToken_invalidToken_returnsNull() {
        assertThat(JwtUtil.parseToken("invalid-token")).isNull();
        assertThat(JwtUtil.parseToken(null)).isNull();
        assertThat(JwtUtil.parseToken("")).isNull();
    }

    @Test
    @DisplayName("generateAdminToken includes role=admin claim")
    void generateAdminToken_hasRoleClaim() {
        String token = JwtUtil.generateAdminToken(1L);
        assertThat(token).isNotBlank();
        Long adminId = JwtUtil.parseAdminToken(token);
        assertThat(adminId).isEqualTo(1L);
        assertThat(JwtUtil.isAdminToken(token)).isTrue();
    }

    @Test
    @DisplayName("parseAdminToken returns null for regular user token")
    void parseAdminToken_regularToken_returnsNull() {
        String token = JwtUtil.generateToken(456L);
        assertThat(JwtUtil.parseAdminToken(token)).isNull();
        assertThat(JwtUtil.isAdminToken(token)).isFalse();
    }

    @Test
    @DisplayName("isAdminToken correctly distinguishes admin vs user tokens")
    void isAdminToken_correctlyDistinguishes() {
        String userToken = JwtUtil.generateToken(1L);
        String adminToken = JwtUtil.generateAdminToken(1L);
        assertThat(JwtUtil.isAdminToken(userToken)).isFalse();
        assertThat(JwtUtil.isAdminToken(adminToken)).isTrue();
    }
}
