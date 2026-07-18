package com.financial.service;

import com.financial.entity.User;
import com.financial.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        userService = new UserService(userRepository, passwordEncoder);

        when(passwordEncoder.encode(any())).thenAnswer(invocation -> "encoded_" + invocation.getArgument(0));
    }

    @Test
    void testRegisterUser_Success() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        User user = userService.registerUser("alice", "password123", "alice@example.com");

        assertNotNull(user);
        assertEquals("alice", user.getUsername());
        assertEquals("encoded_password123", user.getPassword());
        assertEquals("alice@example.com", user.getEmail());
    }

    @Test
    void testRegisterUser_UsernameExists() {
        when(userRepository.existsByUsername("bob")).thenReturn(true);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser("bob", "password123", "bob@example.com");
        });

        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    void testRegisterUser_InvalidPassword() {
        when(userRepository.existsByUsername("charlie")).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser("charlie", "123", "charlie@example.com");
        });

        assertEquals("Password must be at least 6 characters", exception.getMessage());
    }

    @Test
    void testRegisterUser_InvalidEmail() {
        when(userRepository.existsByUsername("dave")).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser("dave", "password123", "invalid-email");
        });

        assertEquals("Invalid email format", exception.getMessage());
    }
}
