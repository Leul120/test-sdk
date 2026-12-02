package com.example.sdkdemo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.sdkdemo.dto.ResetPasswordRequest;
import com.example.sdkdemo.service.RedisCacheService;
import com.example.sdkdemo.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private RedisCacheService redisCacheService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        userController = new UserController(userService, redisCacheService);
    }

    @Test
    void resetPassword_whenServiceCallsSucceeds_shouldInstantiateController() {
        assertNotNull(userController, "UserController should be instantiated");
    }

    @Test
    void resetPassword_whenValidRequest_shouldDelegateToService() {
        String email = "test@example.com";
        String newPassword = "NewPassword123";

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail(email);
        request.setNewPassword(newPassword);

        doNothing().when(userService).resetPassword(email, newPassword);

        userController.resetPassword(request);

        verify(userService).resetPassword(email, newPassword);
    }
}