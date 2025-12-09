package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Tenant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for tenant response data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {
    
    private Long id;
    private String tenantId;
    private String universityName;
    private String domain;
    private String emailDomain;
    private Tenant.TenantStatus status;
    private String contactEmail;
    private String adminEmail;
    private String phone;
    private String address;
    private String timezone;
    private String locale;
    private Map<String, Object> settings;
    private Map<String, Object> themeConfig;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    /**
     * Get full domain with protocol
     */
    public String getFullDomain() {
        return "https://" + domain;
    }
    
    /**
     * Check if tenant is active
     */
    public boolean isActive() {
        return status == Tenant.TenantStatus.ACTIVE;
    }
}