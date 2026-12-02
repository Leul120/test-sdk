package com.example.sdkdemo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.sdkdemo.exception.ResourceNotFoundException;
import com.example.sdkdemo.model.User;
import com.example.sdkdemo.repository.UserRepository;
import com.example.sdkdemo.service.RateLimitService;
import com.example.sdkdemo.service.RedisCacheService;
import com.example.sdkdemo.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RateLimitService rateLimitService;

    @Mock
    private RedisCacheService redisCacheService;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, rateLimitService, redisCacheService);
    }

    @Test
    void resetPassword_whenUserExists_shouldResetPassword() {
        String email = "test@example.com";
        String newPassword = "NewPassword123";

        User user = new User();
        user.setEmail(email);
        user.setPassword("oldPassword");

        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.of(user));

        userService.resetPassword(email, newPassword);

        verify(userRepository).save(user);
        assertEquals(newPassword, user.getPassword());
    }

    @Test
    void resetPassword_whenUserNotExists_shouldThrowResourceNotFoundException() {
        String email = "nonexistent@example.com";
        String newPassword = "NewPassword123";

        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.resetPassword(email, newPassword);
        });
    }
}