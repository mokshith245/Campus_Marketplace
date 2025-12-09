package com.campusmarketplace.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for creating a new tenant (university onboarding)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTenantRequest {
    
    @NotBlank(message = "Tenant ID is required")
    @Size(min = 3, max = 50, message = "Tenant ID must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-z0-9-]+$", message = "Tenant ID can only contain lowercase letters, numbers, and hyphens")
    private String tenantId;
    
    @NotBlank(message = "University name is required")
    @Size(min = 2, max = 255, message = "University name must be between 2 and 255 characters")
    private String universityName;
    
    @NotBlank(message = "Domain is required")
    @Size(min = 3, max = 100, message = "Domain must be between 3 and 100 characters")
    private String domain;
    
    @NotBlank(message = "Email domain is required")
    @Size(min = 3, max = 100, message = "Email domain must be between 3 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Invalid email domain format")
    private String emailDomain;
    
    @Email(message = "Invalid contact email format")
    private String contactEmail;
    
    @Email(message = "Invalid admin email format")
    @NotBlank(message = "Admin email is required")
    private String adminEmail;
    
    @Pattern(regexp = "^[+]?[0-9\\s\\-\\(\\)]{10,20}$", message = "Invalid phone number format")
    private String phone;
    
    @Size(max = 1000, message = "Address cannot exceed 1000 characters")
    private String address;
    
    @Pattern(regexp = "^[A-Za-z_/]+$", message = "Invalid timezone format")
    private String timezone;
    
    @Pattern(regexp = "^[a-z]{2}_[A-Z]{2}$", message = "Invalid locale format (e.g., en_US)")
    private String locale;
    
    private Map<String, Object> settings;
    
    private Map<String, Object> themeConfig;
}