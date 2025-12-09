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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final SecurityContextHelper securityContextHelper;

    /**
     * Get all users with pagination and filters (Admin only)
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(
            UserStatus status,
            UserRole role,
            String search,
            int page,
            int size,
            String sortBy,
            String sortDirection
    ) {
        // Verify admin access
        securityContextHelper.requireAdmin();

        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<User> userPage;
        
        if (search != null && !search.trim().isEmpty()) {
            // Search by name or email
            userPage = userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                search, search, search, pageable
            );
        } else if (status != null && role != null) {
            userPage = userRepository.findByStatusAndRole(status, role, pageable);
        } else if (status != null) {
            userPage = userRepository.findByStatus(status, pageable);
        } else if (role != null) {
            userPage = userRepository.findByRole(role, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        List<UserResponse> users = userPage.getContent().stream()
                .map(userMapper::toUserResponse)
                .collect(Collectors.toList());

        return PageResponse.<UserResponse>builder()
                .content(users)
                .pageNumber(userPage.getNumber())
                .pageSize(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .first(userPage.isFirst())
                .build();
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return userMapper.toUserResponse(user);
    }

    /**
     * Update user details
     */
    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        // Check if user is updating their own profile or is admin
        if (!currentUser.getId().equals(userId) && currentUser.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Access denied");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update fields if provided
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getProfilePictureUrl() != null) {
            user.setProfileImageUrl(request.getProfilePictureUrl());
        }

        user = userRepository.save(user);
        log.info("User updated: {} (ID: {})", user.getEmail(), user.getId());

        return userMapper.toUserResponse(user);
    }

    /**
     * Soft delete user
     */
    @Transactional
    public void deleteUser(Long userId) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        // Check if user is deleting their own account or is admin
        if (!currentUser.getId().equals(userId) && currentUser.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Access denied");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Soft delete by setting status to SUSPENDED
        user.setStatus(UserStatus.SUSPENDED);
        userRepository.save(user);
        
        log.info("User soft deleted: {} (ID: {})", user.getEmail(), user.getId());
    }

    /**
     * Suspend user account (Admin only)
     */
    @Transactional
    public void suspendUser(Long userId, String reason) {
        securityContextHelper.requireAdmin();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.SUSPENDED);
        userRepository.save(user);
        
        log.info("User suspended: {} (ID: {}) - Reason: {}", user.getEmail(), user.getId(), reason);
    }

    /**
     * Activate suspended user (Admin only)
     */
    @Transactional
    public void activateUser(Long userId) {
        securityContextHelper.requireAdmin();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        
        log.info("User activated: {} (ID: {})", user.getEmail(), user.getId());
    }

    /**
     * Get pending approval users (Admin only)
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getPendingUsers(int page, int size) {
        securityContextHelper.requireAdmin();

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> userPage = userRepository.findByStatus(UserStatus.PENDING, pageable);

        List<UserResponse> users = userPage.getContent().stream()
                .map(userMapper::toUserResponse)
                .collect(Collectors.toList());

        return PageResponse.<UserResponse>builder()
                .content(users)
                .pageNumber(userPage.getNumber())
                .pageSize(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .first(userPage.isFirst())
                .build();
    }

    /**
     * Approve pending user (Admin only)
     */
    @Transactional
    public void approveUser(Long userId) {
        securityContextHelper.requireAdmin();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getStatus() != UserStatus.PENDING) {
            throw new RuntimeException("User is not pending approval");
        }

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        
        log.info("User approved: {} (ID: {})", user.getEmail(), user.getId());
    }

    /**
     * Promote user to admin (Admin only)
     */
    @Transactional
    public void promoteToAdmin(Long userId) {
        securityContextHelper.requireAdmin();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() == UserRole.ADMIN) {
            throw new RuntimeException("User is already an admin");
        }

        if (user.getRole() == UserRole.SUPER_ADMIN) {
            throw new RuntimeException("Cannot modify super admin role");
        }

        user.setRole(UserRole.ADMIN);
        userRepository.save(user);
        
        log.info("User promoted to admin: {} (ID: {})", user.getEmail(), user.getId());
    }

    /**
     * Demote admin to student (Admin only)
     */
    @Transactional
    public void demoteToStudent(Long userId) {
        securityContextHelper.requireAdmin();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() == UserRole.STUDENT) {
            throw new RuntimeException("User is already a student");
        }

        if (user.getRole() == UserRole.SUPER_ADMIN) {
            throw new RuntimeException("Cannot modify super admin role");
        }

        user.setRole(UserRole.STUDENT);
        userRepository.save(user);
        
        log.info("User demoted to student: {} (ID: {})", user.getEmail(), user.getId());
    }
}
