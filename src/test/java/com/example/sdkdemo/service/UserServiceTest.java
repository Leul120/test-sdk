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

    @Test
    void searchUsers_whenAllFiltersProvided_shouldReturnFilteredResults() {
        // Given
        String name = "John";
        String email = "test@example.com";
        String role = "ADMIN";
        String department = "Engineering";
        Boolean active = true;

        User user1 = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .role("ADMIN")
                .department("Engineering")
                .active(true)
                .build();

        User user2 = User.builder()
                .id(2L)
                .name("Jane Smith")
                .email("jane@example.com")
                .role("USER")
                .department("Marketing")
                .active(false)
                .build();

        when(userRepository.searchUsers(name, email, role, department, active))
                .thenReturn(Arrays.asList(user1));

        // When
        List<User> result = userService.searchUsers(name, email, role, department, active);

        // Then
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(userRepository).searchUsers(name, email, role, department, active);
    }

    @Test
    void searchUsers_whenAllFiltersNull_shouldReturnAllUsers() {
        // Given
        when(userRepository.searchUsers(null, null, null, null, null))
                .thenReturn(Arrays.asList(
                        User.builder()
                                .id(1L)
                                .name("John")
                                .email("john@example.com")
                                .role("ADMIN")
                                .department("Engineering")
                                .active(true)
                                .build(),
                        User.builder()
                                .id(2L)
                                .name("Jane")
                                .email("jane@example.com")
                                .role("USER")
                                .department("Marketing")
                                .active(false)
                                .build()
                ));

        // When
        List<User> result = userService.searchUsers(null, null, null, null, null);

        // Then
        assertEquals(2, result.size());
        verify(userRepository).searchUsers(null, null, null, null, null);
    }

    @Test
    void getDepartmentSummary_whenActiveCountIsZero_shouldNotThrowArithmeticException() {
        // Given
        String department = "Engineering";

        when(userRepository.findUsersByDepartmentNative(department))
                .thenReturn(Arrays.asList());

        // When
        java.util.Map<String, Object> summary = userService.getDepartmentSummary(department);

        // Then
        assertEquals(department, summary.get("department"));
        assertEquals(0, summary.get("totalUsers"));
        assertEquals(0, summary.get("activeCount"));
        // activeRatio should be totalUsers (0) when activeCount is 0
        assertEquals(Double.valueOf(0), summary.get("activeRatio"));
    }

    @Test
    void getDepartmentSummary_whenActiveUsersExist_shouldCalculateRatio() {
        // Given
        String department = "Engineering";

        when(userRepository.findUsersByDepartmentNative(department))
                .thenReturn(Arrays.asList(
                        User.builder()
                                .department("Engineering")
                                .active(true)
                                .build(),
                        User.builder()
                                .department("Engineering")
                                .active(false)
                                .build()
                ));

        // When
        java.util.Map<String, Object> summary = userService.getDepartmentSummary(department);

        // Then
        assertEquals(department, summary.get("department"));
        assertEquals(2, summary.get("totalUsers"));
        assertEquals(1, summary.get("activeCount"));
        // activeRatio = totalUsers / activeCount = 2 / 1 = 2.0
        assertEquals(Double.valueOf(2.0), summary.get("activeRatio"));
    }

    @Test
    void getRoleActivityAudit_whenActiveCountIsZero_shouldReturnZeroPercent() {
        // Given
        String role = "ADMIN";

        when(userRepository.findUsersForRoleAudit(role))
                .thenReturn(Arrays.asList());

        // When
        java.util.Map<String, Object> result = userService.getRoleActivityAudit(role);

        // Then
        assertEquals(role, result.get("role"));
        assertEquals(0, result.get("total"));
        assertEquals(0, result.get("active"));
        assertEquals(0, result.get("inactive"));
        assertEquals(Integer.valueOf(0), result.get("inactivePercent"));
    }

    @Test
    void getRoleActivityAudit_whenActiveUsersExist_shouldCalculatePercent() {
        // Given
        String role = "ADMIN";

        when(userRepository.findUsersForRoleAudit(role))
                .thenReturn(Arrays.asList(
                        User.builder()
                                .email("test@example.com")
                                .active(true)
                                .build(),
                        User.builder()
                                .email("inactive@example.com")
                                .active(false)
                                .build()
                ));

        // When
        java.util.Map<String, Object> result = userService.getRoleActivityAudit(role);

        // Then
        assertEquals(role, result.get("role"));
        assertEquals(2, result.get("total"));
        assertEquals(1, result.get("active"));
        assertEquals(1, result.get("inactive"));
        // inactivePercent = (inactive * 100) / active = (1 * 100) / 1 = 100
        assertEquals(Integer.valueOf(100), result.get("inactivePercent"));
    }
}