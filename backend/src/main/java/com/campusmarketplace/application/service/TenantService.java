package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CreateTenantRequest;
import com.campusmarketplace.application.dto.TenantResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * TenantService DISABLED - single tenant mode (SJSU only)
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class TenantService {
    
    public TenantResponse createTenant(CreateTenantRequest request) {
        throw new UnsupportedOperationException("Multi-tenant disabled");
    }
    
    public Optional<TenantResponse> getTenant(String tenantId) {
        return Optional.empty();
    }
    
    public List<TenantResponse> getAllTenants() {
        return List.of();
    }
    
    public List<TenantResponse> getActiveTenants() {
        return List.of();
    }
    
    public TenantResponse updateTenant(String tenantId, CreateTenantRequest request) {
        throw new UnsupportedOperationException("Multi-tenant disabled");
    }
    
    public void deleteTenant(String tenantId) {
        throw new UnsupportedOperationException("Multi-tenant disabled");
    }
    
    public boolean isTenantActive(String tenantId) {
        return true; // Always true in single-tenant mode
    }
}
