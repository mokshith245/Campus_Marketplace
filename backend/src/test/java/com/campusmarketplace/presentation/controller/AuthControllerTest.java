package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.*;
import com.campusmarketplace.application.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@DisplayName("AuthController Unit Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private AuthResponse authResponse;
    private UserProfileResponse userProfileResponse;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .email("test@test.edu")
                .password("Password123!")
                .firstName("John")
                .lastName("Doe")
                .phone("1234567890")
                .build();

        loginRequest = LoginRequest.builder()
                .email("test@test.edu")
                .password("Password123!")
                .build();

        authResponse = AuthResponse.builder()
                .token("jwt-token")
                .userId(1L)
                .email("test@test.edu")
                .firstName("John")
                .lastName("Doe")
                .role("STUDENT")
                .status("ACTIVE")
                .emailVerified(true)
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        userProfileResponse = UserProfileResponse.builder()
                .id(1L)
                .email("test@test.edu")
                .firstName("John")
                .lastName("Doe")
                .role("STUDENT")
                .status("ACTIVE")
                .emailVerified(true)
                .build();
    }

    @Test
    @DisplayName("POST /auth/register - Should register user")
    void testRegister() throws Exception {
        // Given
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        // When & Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.email").value("test@test.edu"));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("POST /auth/login - Should login user")
    void testLogin() throws Exception {
        // Given
        when(authService.login(any(LoginRequest.class))).thenReturn(authResponse);

        // When & Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("POST /auth/logout - Should logout user")
    void testLogout() throws Exception {
        // When & Then
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully"));
    }

    @Test
    @DisplayName("POST /auth/verify-email - Should verify email")
    void testVerifyEmail() throws Exception {
        // Given
        doNothing().when(authService).verifyEmail("token123");

        // When & Then
        mockMvc.perform(post("/auth/verify-email")
                        .param("token", "token123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Email verified successfully"));

        verify(authService).verifyEmail("token123");
    }

    @Test
    @DisplayName("POST /auth/resend-verification - Should resend verification")
    void testResendVerification() throws Exception {
        // Given
        doNothing().when(authService).resendVerificationEmail("test@test.edu");

        // When & Then
        mockMvc.perform(post("/auth/resend-verification")
                        .param("email", "test@test.edu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Verification email sent"));

        verify(authService).resendVerificationEmail("test@test.edu");
    }

    @Test
    @DisplayName("POST /auth/forgot-password - Should send reset email")
    void testForgotPassword() throws Exception {
        // Given
        ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                .email("test@test.edu")
                .build();
        doNothing().when(authService).forgotPassword(any(ForgotPasswordRequest.class));

        // When & Then
        mockMvc.perform(post("/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset email sent"));

        verify(authService).forgotPassword(any(ForgotPasswordRequest.class));
    }

    @Test
    @DisplayName("POST /auth/reset-password - Should reset password")
    void testResetPassword() throws Exception {
        // Given
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token("reset-token")
                .newPassword("NewPassword123!")
                .build();
        doNothing().when(authService).resetPassword(any(ResetPasswordRequest.class));

        // When & Then
        mockMvc.perform(post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset successfully"));

        verify(authService).resetPassword(any(ResetPasswordRequest.class));
    }

    @Test
    @DisplayName("GET /auth/me - Should get current user")
    void testGetCurrentUser() throws Exception {
        // Given
        when(authService.getCurrentUserProfile()).thenReturn(userProfileResponse);

        // When & Then
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("test@test.edu"));

        verify(authService).getCurrentUserProfile();
    }

    @Test
    @DisplayName("PUT /auth/profile - Should update profile")
    void testUpdateProfile() throws Exception {
        // Given
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .firstName("Updated")
                .lastName("Name")
                .build();
        when(authService.updateCurrentUserProfile(any(UpdateProfileRequest.class))).thenReturn(userProfileResponse);

        // When & Then
        mockMvc.perform(put("/auth/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(authService).updateCurrentUserProfile(any(UpdateProfileRequest.class));
    }

    @Test
    @DisplayName("PUT /auth/change-password - Should change password")
    void testChangePassword() throws Exception {
        // Given
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .currentPassword("OldPassword123!")
                .newPassword("NewPassword123!")
                .build();
        doNothing().when(authService).changePassword(any(ChangePasswordRequest.class));

        // When & Then
        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));

        verify(authService).changePassword(any(ChangePasswordRequest.class));
    }

    @Test
    @DisplayName("POST /auth/refresh-token - Should return placeholder")
    void testRefreshToken() throws Exception {
        // When & Then
        mockMvc.perform(post("/auth/refresh-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Refresh token endpoint - coming soon"));
    }
}

