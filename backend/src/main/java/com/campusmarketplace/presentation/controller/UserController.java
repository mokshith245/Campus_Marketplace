package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.UpdateUserRequest;
import com.campusmarketplace.application.dto.UserResponse;
import com.campusmarketplace.application.service.UserService;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.entity.UserStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all users", description = "Get all users with pagination and filters (Admin only)")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        PageResponse<UserResponse> users = userService.getAllUsers(
            status, role, search, page, size, sortBy, sortDirection
        );
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Get user details by ID")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Update user details")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        UserResponse user = userService.updateUser(id, request);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Soft delete user account")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }

    @PostMapping("/{id}/suspend")
    @Operation(summary = "Suspend user", description = "Suspend user account (Admin only)")
    public ResponseEntity<Map<String, String>> suspendUser(
            @PathVariable Long id,
            @RequestParam(required = false) String reason
    ) {
        userService.suspendUser(id, reason);
        return ResponseEntity.ok(Map.of("message", "User suspended successfully"));
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate user", description = "Activate suspended user (Admin only)")
    public ResponseEntity<Map<String, String>> activateUser(@PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.ok(Map.of("message", "User activated successfully"));
    }

    @GetMapping("/pending-approval")
    @Operation(summary = "Get pending users", description = "Get pending approval users (Admin only)")
    public ResponseEntity<PageResponse<UserResponse>> getPendingUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResponse<UserResponse> users = userService.getPendingUsers(page, size);
        return ResponseEntity.ok(users);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve user", description = "Approve pending user (Admin only)")
    public ResponseEntity<Map<String, String>> approveUser(@PathVariable Long id) {
        userService.approveUser(id);
        return ResponseEntity.ok(Map.of("message", "User approved successfully"));
    }

    @PostMapping("/{id}/promote")
    @Operation(summary = "Promote to admin", description = "Promote user to admin role (Admin only)")
    public ResponseEntity<Map<String, String>> promoteToAdmin(@PathVariable Long id) {
        userService.promoteToAdmin(id);
        return ResponseEntity.ok(Map.of("message", "User promoted to admin successfully"));
    }

    @PostMapping("/{id}/demote")
    @Operation(summary = "Demote to student", description = "Demote admin to student role (Admin only)")
    public ResponseEntity<Map<String, String>> demoteToStudent(@PathVariable Long id) {
        userService.demoteToStudent(id);
        return ResponseEntity.ok(Map.of("message", "User demoted to student successfully"));
    }
}
