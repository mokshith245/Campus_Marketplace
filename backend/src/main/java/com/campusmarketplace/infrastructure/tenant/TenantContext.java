package com.campusmarketplace.infrastructure.tenant;

/**
 * Utility class to manage tenant context throughout the application.
 * Uses ThreadLocal to store the current tenant identifier for each request.
 */
public class TenantContext {
    
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    
    /**
     * Set the current tenant for the current thread
     * @param tenantId The tenant identifier
     */
    public static void setCurrentTenant(String tenantId) {
        currentTenant.set(tenantId);
    }
    
    /**
     * Get the current tenant for the current thread
     * @return The current tenant identifier
     */
    public static String getCurrentTenant() {
        return currentTenant.get();
    }
    
    /**
     * Clear the current tenant context
     */
    public static void clear() {
        currentTenant.remove();
    }
    
    /**
     * Check if a tenant is currently set
     * @return true if tenant is set, false otherwise
     */
    public static boolean hasTenant() {
        return currentTenant.get() != null;
    }
}