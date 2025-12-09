package com.campusmarketplace.infrastructure.security;

import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityContextHelper {

    private final UserRepository userRepository;

    public UserPrincipal getCurrentUserPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) authentication.getPrincipal();
        }
        return null;
    }

    public User getCurrentUser() {
        UserPrincipal principal = getCurrentUserPrincipal();
        if (principal == null) {
            throw new RuntimeException("No authenticated user found");
        }
        
        return userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Long getCurrentUserId() {
        UserPrincipal user = getCurrentUserPrincipal();
        return user != null ? user.getUserId() : null;
    }

    public Long getCurrentTenantId() {
        UserPrincipal user = getCurrentUserPrincipal();
        return user != null ? user.getTenantId() : null;
    }

    public String getCurrentUserEmail() {
        UserPrincipal user = getCurrentUserPrincipal();
        return user != null ? user.getEmail() : null;
    }

    public String getCurrentUserRole() {
        UserPrincipal user = getCurrentUserPrincipal();
        return user != null ? user.getRole() : null;
    }

    public boolean isAdmin() {
        String role = getCurrentUserRole();
        return "ADMIN".equals(role) || "SUPER_ADMIN".equals(role);
    }

    public void requireAdmin() {
        if (!isAdmin()) {
            throw new RuntimeException("Admin access required");
        }
    }

    public boolean isSuperAdmin() {
        return "SUPER_ADMIN".equals(getCurrentUserRole());
    }

    public boolean isOwner(Long userId) {
        Long currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(userId);
    }

    public boolean isOwnerOrAdmin(Long userId) {
        return isOwner(userId) || isAdmin();
    }
}
