package se.slticker.service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.slticker.entity.User;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class UserServiceTest {

    @Inject
    UserService userService;

    @BeforeEach
    @Transactional
    void setup() {
        User.deleteAll();
    }

    @Test
    @Transactional
    void register_withValidCredentials_createsUser() {
        User user = userService.register("testuser", "password123");

        assertNotNull(user);
        assertNotNull(user.id);
        assertEquals("testuser", user.username);
        assertNotEquals("password123", user.passwordHash); // Password should be hashed
    }

    @Test
    @Transactional
    void register_withExistingUsername_throwsException() {
        userService.register("testuser", "password123");

        assertThrows(IllegalArgumentException.class, () -> {
            userService.register("testuser", "differentpassword");
        });
    }

    @Test
    @Transactional
    void register_withShortPassword_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            userService.register("testuser", "ab");
        });
    }

    @Test
    @Transactional
    void authenticate_withValidCredentials_returnsUser() {
        userService.register("testuser", "password123");

        User user = userService.authenticate("testuser", "password123");

        assertNotNull(user);
        assertEquals("testuser", user.username);
    }

    @Test
    @Transactional
    void authenticate_withInvalidPassword_returnsNull() {
        userService.register("testuser", "password123");

        User user = userService.authenticate("testuser", "wrongpassword");

        assertNull(user);
    }

    @Test
    @Transactional
    void authenticate_withNonexistentUser_returnsNull() {
        User user = userService.authenticate("nonexistent", "password123");

        assertNull(user);
    }
}
