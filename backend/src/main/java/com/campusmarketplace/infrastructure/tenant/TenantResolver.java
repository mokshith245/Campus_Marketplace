package com.campusmarketplace.infrastructure.tenant;

import com.campusmarketplace.domain.repository.TenantRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Resolves tenant information from HTTP requests.
 * Supports subdomain-based tenant resolution (e.g., stonybrook.campusmarket.com)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantResolver {
    
    private final TenantRepository tenantRepository;
    
    @Value("${app.multi-tenant.master-domain}")
    private String masterDomain;
    
    @Value("${app.multi-tenant.default-tenant}")
    private String defaultTenant;
    
    /**
     * Resolve tenant from HTTP request based on subdomain
     * @param request The HTTP servlet request
     * @return The tenant identifier
     */
    public String resolveTenant(HttpServletRequest request) {
        String host = request.getServerName();
        
        // First, always check for X-Tenant-ID header (works for all environments)
        String tenantHeader = request.getHeader("X-Tenant-ID");
        if (StringUtils.hasText(tenantHeader)) {
            log.debug("Resolved tenant from X-Tenant-ID header: {}", tenantHeader);
            return tenantHeader;
        }
        
        // Handle localhost and direct IP access for development
        if (host.equals("localhost") || host.matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) {
            log.debug("Localhost/IP access without tenant header, using default: {}", defaultTenant);
            return defaultTenant;
        }
        
        // Handle AWS ELB and other non-subdomain hosts
        if (host.contains("elb.amazonaws.com") || host.contains("cloudfront.net")) {
            log.debug("AWS infrastructure host without tenant header, using default: {}", defaultTenant);
            return defaultTenant;
        }
        
        // Extract subdomain from host
        String tenant = extractSubdomain(host);
        
        // If no subdomain found, use default tenant
        if (!StringUtils.hasText(tenant)) {
            log.debug("No subdomain found, using default tenant: {}", defaultTenant);
            return defaultTenant;
        }
        
        log.debug("Resolved tenant from subdomain: {}", tenant);
        return tenant;
    }
    
    /**
     * Extract subdomain from hostname
     * @param host The hostname
     * @return The subdomain as tenant identifier
     */
    private String extractSubdomain(String host) {
        if (!StringUtils.hasText(host)) {
            return null;
        }
        
        // Remove port if present
        if (host.contains(":")) {
            host = host.substring(0, host.indexOf(":"));
        }
        
        // Check if this is the master domain
        if (host.equals(masterDomain) || host.endsWith("." + masterDomain)) {
            // Extract subdomain
            if (host.equals(masterDomain)) {
                return null; // No subdomain
            }
            
            String subdomain = host.substring(0, host.length() - masterDomain.length() - 1);
            
            // Handle multiple subdomains (take the last one)
            if (subdomain.contains(".")) {
                subdomain = subdomain.substring(subdomain.lastIndexOf(".") + 1);
            }
            
            return subdomain;
        }
        
        return null;
    }
    
    /**
     * Validate tenant identifier format and existence
     * @param tenantId The tenant identifier to validate
     * @return true if valid and exists, false otherwise
     */
    public boolean isValidTenant(String tenantId) {
        if (!StringUtils.hasText(tenantId)) {
            return false;
        }
        
        // Tenant ID should be alphanumeric with hyphens, 3-50 characters
        if (!tenantId.matches("^[a-z0-9-]{3,50}$")) {
            return false;
        }
        
        // Check if tenant exists in database
        try {
            return tenantRepository.existsByTenantId(tenantId);
        } catch (Exception e) {
            log.error("Error checking if tenant exists: {}", tenantId, e);
            return false;
        }
    }
}