package com.campus.grievance.security;

import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private final String secret = "404E635266556A586E3272357538782F413F4428472B4B6250655368566D5970";

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", secret);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 3600000L); // 1 hour
    }

    @Test
    void generateAndValidateToken_Success() {
        User user = User.builder()
                .id(100L)
                .email("student@campus.edu")
                .fullName("Test Student")
                .role(Role.STUDENT)
                .build();

        String token = jwtTokenProvider.generateToken(user);
        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
        assertEquals("student@campus.edu", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.jwt.token"));
    }

    @Test
    void validateToken_ExpiredToken_ReturnsFalse() {
        JwtTokenProvider expiredProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(expiredProvider, "jwtSecret", secret);
        ReflectionTestUtils.setField(expiredProvider, "jwtExpirationMs", -1000L); // Expired 1 sec ago

        User user = User.builder()
                .id(101L)
                .email("expired@campus.edu")
                .fullName("Expired User")
                .role(Role.STUDENT)
                .build();

        String token = expiredProvider.generateToken(user);
        assertFalse(jwtTokenProvider.validateToken(token));
    }
}
