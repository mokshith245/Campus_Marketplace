package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.*;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.entity.UserStatus;
import com.campusmarketplace.domain.repository.UserRepository;
import com.campusmarketplace.infrastructure.security.JwtUtil;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private EmailService emailService;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@test.edu")
                .password("$2a$12$encodedPassword")
                .firstName("John")
                .lastName("Doe")
                .phone("1234567890")
                .role(UserRole.STUDENT)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build();

        registerRequest = RegisterRequest.builder()
                .email("newuser@test.edu")
                .password("Password123!")
                .firstName("Jane")
                .lastName("Smith")
                .phone("9876543210")
                .build();

        loginRequest = LoginRequest.builder()
                .email("test@test.edu")
                .password("Password123!")
                .build();
    }

    @Test
    @DisplayName("Should register new user successfully")
    void testRegisterSuccess() {
        // Given
        when(userRepository.existsByEmail("newuser@test.edu")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("$2a$12$encoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(anyString(), any(), any(), anyString())).thenReturn("jwt-token");
        doNothing().when(emailService).sendVerificationEmail(anyString(), anyString(), anyString());

        // When
        AuthResponse response = authService.register(registerRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals(1L, response.getUserId());
        verify(userRepository).existsByEmail("newuser@test.edu");
        verify(userRepository).save(any(User.class));
        verify(emailService).sendVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void testRegisterDuplicateEmail() {
        // Given
        when(userRepository.existsByEmail("newuser@test.edu")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.register(registerRequest);
        });

        assertEquals("Email already registered", exception.getMessage());
        verify(userRepository).existsByEmail("newuser@test.edu");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should login user successfully")
    void testLoginSuccess() {
        // Given
        when(userRepository.findByEmail("test@test.edu")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("Password123!", "$2a$12$encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), any(), any(), anyString())).thenReturn("jwt-token");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        AuthResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        verify(userRepository).findByEmail("test@test.edu");
        verify(passwordEncoder).matches("Password123!", "$2a$12$encodedPassword");
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void testLoginUserNotFound() {
        // Given
        when(userRepository.findByEmail("test@test.edu")).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });

        assertEquals("Invalid email or password", exception.getMessage());
        verify(userRepository).findByEmail("test@test.edu");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw exception when password is incorrect")
    void testLoginWrongPassword() {
        // Given
        when(userRepository.findByEmail("test@test.edu")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("Password123!", "$2a$12$encodedPassword")).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });

        assertEquals("Invalid email or password", exception.getMessage());
        verify(userRepository).findByEmail("test@test.edu");
        verify(passwordEncoder).matches("Password123!", "$2a$12$encodedPassword");
    }

    @Test
    @DisplayName("Should throw exception when account is suspended")
    void testLoginSuspendedAccount() {
        // Given
        testUser.setStatus(UserStatus.SUSPENDED);
        when(userRepository.findByEmail("test@test.edu")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("Password123!", "$2a$12$encodedPassword")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });

        assertEquals("Account has been suspended", exception.getMessage());
    }

    @Test
    @DisplayName("Should verify email successfully")
    void testVerifyEmail() {
        // Given
        testUser.setStatus(UserStatus.PENDING);
        testUser.setEmailVerified(false);
        testUser.setVerificationToken("token123");
        when(userRepository.findByVerificationToken("token123")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(emailService).sendWelcomeEmail(anyString(), anyString());

        // When
        authService.verifyEmail("token123");

        // Then
        assertTrue(testUser.getEmailVerified());
        assertNull(testUser.getVerificationToken());
        assertEquals(UserStatus.ACTIVE, testUser.getStatus());
        verify(userRepository).findByVerificationToken("token123");
        verify(emailService).sendWelcomeEmail(anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw exception for invalid verification token")
    void testVerifyEmailInvalidToken() {
        // Given
        when(userRepository.findByVerificationToken("invalid")).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.verifyEmail("invalid");
        });

        assertEquals("Invalid verification token", exception.getMessage());
        verify(userRepository).findByVerificationToken("invalid");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should resend verification email")
    void testResendVerificationEmail() {
        // Given
        testUser.setEmailVerified(false);
        testUser.setVerificationToken(null);
        when(userRepository.findByEmail("test@test.edu")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(emailService).sendVerificationEmail(anyString(), anyString(), anyString());

        // When
        authService.resendVerificationEmail("test@test.edu");

        // Then
        assertNotNull(testUser.getVerificationToken());
        verify(userRepository).findByEmail("test@test.edu");
        verify(emailService).sendVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw exception when email already verified")
    void testResendVerificationEmailAlreadyVerified() {
        // Given
        testUser.setEmailVerified(true);
        when(userRepository.findByEmail("test@test.edu")).thenReturn(Optional.of(testUser));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.resendVerificationEmail("test@test.edu");
        });

        assertEquals("Email already verified", exception.getMessage());
        verify(userRepository).findByEmail("test@test.edu");
        verify(emailService, never()).sendVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should send forgot password email")
    void testForgotPassword() {
        // Given
        ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                .email("test@test.edu")
                .build();
        when(userRepository.findByEmail("test@test.edu")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(emailService).sendPasswordResetEmail(anyString(), anyString(), anyString());

        // When
        authService.forgotPassword(request);

        // Then
        assertNotNull(testUser.getPasswordResetToken());
        assertNotNull(testUser.getPasswordResetTokenExpiry());
        verify(userRepository).findByEmail("test@test.edu");
        verify(emailService).sendPasswordResetEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should reset password successfully")
    void testResetPassword() {
        // Given
        testUser.setPasswordResetToken("reset-token");
        testUser.setPasswordResetTokenExpiry(LocalDateTime.now().plusHours(1));
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token("reset-token")
                .newPassword("NewPassword123!")
                .build();
        when(userRepository.findByPasswordResetToken("reset-token")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("$2a$12$newEncoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        authService.resetPassword(request);

        // Then
        assertEquals("$2a$12$newEncoded", testUser.getPassword());
        assertNull(testUser.getPasswordResetToken());
        assertNull(testUser.getPasswordResetTokenExpiry());
        verify(userRepository).findByPasswordResetToken("reset-token");
        verify(passwordEncoder).encode("NewPassword123!");
    }

    @Test
    @DisplayName("Should throw exception when reset token expired")
    void testResetPasswordExpiredToken() {
        // Given
        testUser.setPasswordResetToken("reset-token");
        testUser.setPasswordResetTokenExpiry(LocalDateTime.now().minusHours(2));
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token("reset-token")
                .newPassword("NewPassword123!")
                .build();
        when(userRepository.findByPasswordResetToken("reset-token")).thenReturn(Optional.of(testUser));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.resetPassword(request);
        });

        assertEquals("Reset token has expired", exception.getMessage());
        verify(userRepository).findByPasswordResetToken("reset-token");
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    @DisplayName("Should change password successfully")
    void testChangePassword() {
        // Given
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .currentPassword("OldPassword123!")
                .newPassword("NewPassword123!")
                .build();
        when(securityContextHelper.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("OldPassword123!", "$2a$12$encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("$2a$12$newEncoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        authService.changePassword(request);

        // Then
        assertEquals("$2a$12$newEncoded", testUser.getPassword());
        verify(securityContextHelper).getCurrentUserId();
        verify(passwordEncoder).matches("OldPassword123!", "$2a$12$encodedPassword");
        verify(passwordEncoder).encode("NewPassword123!");
    }

    @Test
    @DisplayName("Should throw exception when current password is incorrect")
    void testChangePasswordWrongCurrentPassword() {
        // Given
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .currentPassword("WrongPassword")
                .newPassword("NewPassword123!")
                .build();
        when(securityContextHelper.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("WrongPassword", "$2a$12$encodedPassword")).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.changePassword(request);
        });

        assertEquals("Current password is incorrect", exception.getMessage());
        verify(passwordEncoder).matches("WrongPassword", "$2a$12$encodedPassword");
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    @DisplayName("Should get current user profile")
    void testGetCurrentUserProfile() {
        // Given
        when(securityContextHelper.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        UserProfileResponse response = authService.getCurrentUserProfile();

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("test@test.edu", response.getEmail());
        assertEquals("John", response.getFirstName());
        verify(securityContextHelper).getCurrentUserId();
        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("Should update current user profile")
    void testUpdateCurrentUserProfile() {
        // Given
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .firstName("Updated")
                .lastName("Name")
                .phone("9999999999")
                .build();
        when(securityContextHelper.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        UserProfileResponse response = authService.updateCurrentUserProfile(request);

        // Then
        assertNotNull(response);
        assertEquals("Updated", testUser.getFirstName());
        assertEquals("Name", testUser.getLastName());
        assertEquals("9999999999", testUser.getPhone());
        verify(securityContextHelper).getCurrentUserId();
        verify(userRepository).save(testUser);
    }
}

