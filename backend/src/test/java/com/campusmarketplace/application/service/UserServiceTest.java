package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.UpdateUserRequest;
import com.campusmarketplace.application.dto.UserResponse;
import com.campusmarketplace.application.mapper.UserMapper;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.entity.UserStatus;
import com.campusmarketplace.domain.repository.UserRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private User adminUser;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@test.edu")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        adminUser = User.builder()
                .id(2L)
                .email("admin@test.edu")
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        userResponse = UserResponse.builder()
                .userId(1L)
                .email("test@test.edu")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Should get all users with pagination")
    void testGetAllUsers() {
        // Given
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, PageRequest.of(0, 20), 1);
        when(securityContextHelper.getCurrentUser()).thenReturn(adminUser);
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findAll(any(Pageable.class))).thenReturn(userPage);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        // When
        PageResponse<UserResponse> result = userService.getAllUsers(null, null, null, 0, 20, "createdAt", "asc");

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(securityContextHelper).requireAdmin();
        verify(userRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should get user by ID")
    void testGetUserById() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userMapper.toUserResponse(testUser)).thenReturn(userResponse);

        // When
        UserResponse result = userService.getUserById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void testGetUserByIdNotFound() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserById(999L);
        });

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    @DisplayName("Should update user when user is owner")
    void testUpdateUserAsOwner() {
        // Given
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Updated")
                .lastName("Name")
                .build();
        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        // When
        UserResponse result = userService.updateUser(1L, request);

        // Then
        assertNotNull(result);
        assertEquals("Updated", testUser.getFirstName());
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should update user when admin")
    void testUpdateUserAsAdmin() {
        // Given
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Updated")
                .build();
        when(securityContextHelper.getCurrentUser()).thenReturn(adminUser);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        // When
        userService.updateUser(1L, request);

        // Then
        assertEquals("Updated", testUser.getFirstName());
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw exception when unauthorized update")
    void testUpdateUserUnauthorized() {
        // Given
        User otherUser = User.builder().id(3L).role(UserRole.STUDENT).build();
        UpdateUserRequest request = UpdateUserRequest.builder().firstName("Updated").build();
        when(securityContextHelper.getCurrentUser()).thenReturn(otherUser);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.updateUser(1L, request);
        });

        assertEquals("Access denied", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should soft delete user")
    void testDeleteUser() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.deleteUser(1L);

        // Then
        assertEquals(UserStatus.SUSPENDED, testUser.getStatus());
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should suspend user (Admin only)")
    void testSuspendUser() {
        // Given
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.suspendUser(1L, "Violation");

        // Then
        assertEquals(UserStatus.SUSPENDED, testUser.getStatus());
        verify(securityContextHelper).requireAdmin();
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should activate user (Admin only)")
    void testActivateUser() {
        // Given
        testUser.setStatus(UserStatus.SUSPENDED);
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.activateUser(1L);

        // Then
        assertEquals(UserStatus.ACTIVE, testUser.getStatus());
        verify(securityContextHelper).requireAdmin();
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should get pending users (Admin only)")
    void testGetPendingUsers() {
        // Given
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, PageRequest.of(0, 20), 1);
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findByStatus(UserStatus.PENDING, any(Pageable.class))).thenReturn(userPage);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        // When
        PageResponse<UserResponse> result = userService.getPendingUsers(0, 20);

        // Then
        assertNotNull(result);
        verify(securityContextHelper).requireAdmin();
        verify(userRepository).findByStatus(UserStatus.PENDING, any(Pageable.class));
    }

    @Test
    @DisplayName("Should approve pending user")
    void testApproveUser() {
        // Given
        testUser.setStatus(UserStatus.PENDING);
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.approveUser(1L);

        // Then
        assertEquals(UserStatus.ACTIVE, testUser.getStatus());
        verify(securityContextHelper).requireAdmin();
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw exception when approving non-pending user")
    void testApproveUserNotPending() {
        // Given
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.approveUser(1L);
        });

        assertEquals("User is not pending approval", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should promote user to admin")
    void testPromoteToAdmin() {
        // Given
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.promoteToAdmin(1L);

        // Then
        assertEquals(UserRole.ADMIN, testUser.getRole());
        verify(securityContextHelper).requireAdmin();
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw exception when promoting already admin")
    void testPromoteToAdminAlreadyAdmin() {
        // Given
        testUser.setRole(UserRole.ADMIN);
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.promoteToAdmin(1L);
        });

        assertEquals("User is already an admin", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should demote admin to student")
    void testDemoteToStudent() {
        // Given
        testUser.setRole(UserRole.ADMIN);
        doNothing().when(securityContextHelper).requireAdmin();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.demoteToStudent(1L);

        // Then
        assertEquals(UserRole.STUDENT, testUser.getRole());
        verify(securityContextHelper).requireAdmin();
        verify(userRepository).save(testUser);
    }
}

