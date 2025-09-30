package com.challenge.visa.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserEntity() {
        User user = new User();
        user.setId(1L);
        user.setUsername("maria");
        user.setPassword("123");

        assertEquals(1L, user.getId());
        assertEquals("maria", user.getUsername());
        assertEquals("123", user.getPassword());
        assertEquals(user, user); // equals
        assertEquals(user.hashCode(), user.hashCode()); // hashCode
    }

    @Test
    void shouldTestUserEntityMethods() {
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("maria");
        user1.setPassword("123");
        user1.setRole("USER");

        User user2 = new User("maria", "123");
        user2.setId(1L);
        user2.setRole("USER");

        User user3 = new User();
        user3.setId(2L);
        user3.setUsername("joao");
        user3.setPassword("456");
        user3.setRole("ADMIN");

        assertEquals(1L, user1.getId());
        assertEquals("maria", user1.getUsername());
        assertEquals("123", user1.getPassword());
        assertEquals("USER", user1.getRole());

        assertEquals(user1, user2);
        assertNotEquals(user1, user3);
        assertNotEquals(user1, null);
        assertNotEquals(user1, "string");
        assertEquals(user1.hashCode(), user2.hashCode());
        assertNotEquals(user1.hashCode(), user3.hashCode());

        assertTrue(user1.toString().contains("User"));

        assertTrue(user1.canEqual(user2));
        assertFalse(user1.canEqual("string"));

        assertTrue(user1.isAccountNonExpired());
        assertTrue(user1.isAccountNonLocked());
        assertTrue(user1.isCredentialsNonExpired());
        assertTrue(user1.isEnabled());

        assertNotNull(user1.getAuthorities());
        assertFalse(user1.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("USER")));
    }


}