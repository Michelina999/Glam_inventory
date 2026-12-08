package com.michelina.glaminventory.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtServiceTest {

    // Test-only secret (at least 32 characters for HS256).
    private static final String TEST_SECRET = "glam-inventory-test-secret-0123456789abcdef";

    private final JwtService jwtService = new JwtService(TEST_SECRET, 86400000L);

    private UserDetails user(String username) {
        return new User(username, "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void generateToken_extractUsernameReturnsSameUsername() {
        String token = jwtService.generateToken(user("michelina"));

        assertEquals("michelina", jwtService.extractUsername(token));
    }

    @Test
    void isTokenValid_sameUser_returnsTrue() {
        String token = jwtService.generateToken(user("michelina"));

        assertTrue(jwtService.isTokenValid(token, user("michelina")));
    }

    @Test
    void isTokenValid_differentUser_returnsFalse() {
        String token = jwtService.generateToken(user("michelina"));

        assertFalse(jwtService.isTokenValid(token, user("otra-persona")));
    }
}
