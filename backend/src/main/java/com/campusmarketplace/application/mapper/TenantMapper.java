package com.campusmarketplace.application.mapper;

import com.campusmarketplace.application.dto.CreateTenantRequest;
import com.campusmarketplace.application.dto.TenantResponse;
import com.campusmarketplace.domain.entity.Tenant;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for converting between Tenant entities and DTOs
 */
@Component
public class TenantMapper {
    
    /**
     * Convert CreateTenantRequest to Tenant entity
     */
    public Tenant toEntity(CreateTenantRequest request) {
        return Tenant.builder()
                .tenantId(request.getTenantId())
                .universityName(request.getUniversityName())
                .domain(request.getDomain())
                .emailDomain(request.getEmailDomain())
                .databaseName("campus_marketplace_" + request.getTenantId())
                .contactEmail(request.getContactEmail())
                .adminEmail(request.getAdminEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .locale(request.getLocale() != null ? request.getLocale() : "en_US")
                .settings(request.getSettings() != null ? request.getSettings() : new HashMap<>())
                .themeConfig(request.getThemeConfig() != null ? request.getThemeConfig() : new HashMap<>())
                .status(Tenant.TenantStatus.PENDING_SETUP)
                .build();
    }
    
    /**
     * Convert Tenant entity to TenantResponse
     */
    public TenantResponse toResponse(Tenant tenant) {
        return TenantResponse.builder()
                .id(tenant.getId())
                .tenantId(tenant.getTenantId())
                .universityName(tenant.getUniversityName())
                .domain(tenant.getDomain())
                .emailDomain(tenant.getEmailDomain())
                .status(tenant.getStatus())
                .contactEmail(tenant.getContactEmail())
                .adminEmail(tenant.getAdminEmail())
                .phone(tenant.getPhone())
                .address(tenant.getAddress())
                .timezone(tenant.getTimezone())
                .locale(tenant.getLocale())
                .settings(tenant.getSettings())
                .themeConfig(tenant.getThemeConfig())
                .createdAt(tenant.getCreatedAt())
                .updatedAt(tenant.getUpdatedAt())
                .createdBy(tenant.getCreatedBy())
                .updatedBy(tenant.getUpdatedBy())
                .build();
    }
    
    /**
     * Convert list of Tenant entities to list of TenantResponse
     */
    public List<TenantResponse> toResponseList(List<Tenant> tenants) {
        return tenants.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Update existing tenant entity with new data
     */
    public void updateEntity(Tenant existingTenant, CreateTenantRequest request) {
        existingTenant.setUniversityName(request.getUniversityName());
        existingTenant.setDomain(request.getDomain());
        existingTenant.setEmailDomain(request.getEmailDomain());
        existingTenant.setContactEmail(request.getContactEmail());
        existingTenant.setAdminEmail(request.getAdminEmail());
        existingTenant.setPhone(request.getPhone());
        existingTenant.setAddress(request.getAddress());
        
        if (request.getTimezone() != null) {
            existingTenant.setTimezone(request.getTimezone());
        }
        
        if (request.getLocale() != null) {
            existingTenant.setLocale(request.getLocale());
        }
        
        if (request.getSettings() != null) {
            existingTenant.setSettings(request.getSettings());
        }
        
        if (request.getThemeConfig() != null) {
            existingTenant.setThemeConfig(request.getThemeConfig());
        }
    }
}