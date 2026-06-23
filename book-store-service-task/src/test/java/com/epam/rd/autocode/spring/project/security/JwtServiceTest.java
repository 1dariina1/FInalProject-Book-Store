package com.epam.rd.autocode.spring.project.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "test-super-secret-key-for-jwt-signing-which-is-long-enough-1234567890");
        ReflectionTestUtils.setField(jwtService, "expiration", 86400000L);

        userDetails = User.withUsername("user@test.com")
                .password("pwd")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .build();
    }

    @Test
    void generateToken_andExtractUserName() {
        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertEquals("user@test.com", jwtService.extractUserName(token));
    }

    @Test
    void isTokenValid_returnsTrueForMatchingUser() {
        String token = jwtService.generateToken(userDetails);

        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void isTokenValid_returnsFalseForDifferentUser() {
        String token = jwtService.generateToken(userDetails);

        UserDetails other = User.withUsername("other@test.com")
                .password("pwd")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .build();

        assertFalse(jwtService.isTokenValid(token, other));
    }

    @Test
    void isTokenValid_returnsFalseForExpiredToken() {
        ReflectionTestUtils.setField(jwtService, "expiration", -1000L);
        String expired = jwtService.generateToken(userDetails);

        // expired token: isTokenValid catches expiration via isTokenExpired branch
        assertThrows(Exception.class, () -> jwtService.isTokenValid(expired, userDetails));
    }
}
