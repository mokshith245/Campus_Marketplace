package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Tenant entity operations
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {
    
    /**
     * Find tenant by tenant ID
     */
    Optional<Tenant> findByTenantId(String tenantId);
    
    /**
     * Find tenant by domain
     */
    Optional<Tenant> findByDomain(String domain);
    
    /**
     * Find tenant by email domain
     */
    Optional<Tenant> findByEmailDomain(String emailDomain);
    
    /**
     * Find all active tenants
     */
    List<Tenant> findByStatus(Tenant.TenantStatus status);
    
    /**
     * Check if tenant ID exists
     */
    boolean existsByTenantId(String tenantId);
    
    /**
     * Check if domain exists
     */
    boolean existsByDomain(String domain);
    
    /**
     * Check if email domain exists
     */
    boolean existsByEmailDomain(String emailDomain);
    
    /**
     * Find tenants by university name (case-insensitive search)
     */
    @Query("SELECT t FROM Tenant t WHERE LOWER(t.universityName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Tenant> findByUniversityNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Find all active tenants ordered by creation date
     */
    @Query("SELECT t FROM Tenant t WHERE t.status = 'ACTIVE' ORDER BY t.createdAt DESC")
    List<Tenant> findActiveTenantsOrderByCreatedAt();
    
    /**
     * Count active tenants
     */
    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.status = 'ACTIVE'")
    long countActiveTenants();
}