package com.epam.rd.autocode.spring.project.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthResponseTest {

    @Test
    void gettersSettersEqualsHashCodeToString() {
        AuthResponse response = new AuthResponse("token", "a@a.com", "ROLE_CUSTOMER", "Name");

        assertEquals("token", response.getToken());
        assertEquals("a@a.com", response.getEmail());
        assertEquals("ROLE_CUSTOMER", response.getRole());
        assertEquals("Name", response.getName());

        AuthResponse other = new AuthResponse(null, null, null, null);
        other.setToken("token");
        other.setEmail("a@a.com");
        other.setRole("ROLE_CUSTOMER");
        other.setName("Name");

        assertEquals(response, other);
        assertEquals(response.hashCode(), other.hashCode());
        assertNotNull(response.toString());

        assertEquals(response, response);
        assertNotEquals(response, null);
        assertNotEquals(response, "string");
        assertNotEquals(response, new AuthResponse("x", "x", "x", "x"));
    }
}
