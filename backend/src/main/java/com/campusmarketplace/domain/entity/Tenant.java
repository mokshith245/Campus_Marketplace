package com.campusmarketplace.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Tenant entity representing a university in the multi-tenant system
 */
@Entity
@Table(name = "tenants")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tenant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "tenant_id", unique = true, nullable = false, length = 50)
    private String tenantId;
    
    @Column(name = "university_name", nullable = false)
    private String universityName;
    
    @Column(name = "domain", unique = true, nullable = false, length = 100)
    private String domain;
    
    @Column(name = "email_domain", nullable = false, length = 100)
    private String emailDomain;
    
    @Column(name = "database_name", nullable = false, length = 100)
    private String databaseName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TenantStatus status = TenantStatus.ACTIVE;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = Map.of();
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "theme_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> themeConfig = Map.of();
    
    @Column(name = "contact_email")
    private String contactEmail;
    
    @Column(name = "admin_email")
    private String adminEmail;
    
    @Column(name = "phone", length = 50)
    private String phone;
    
    @Column(name = "address", columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "timezone", length = 50)
    @Builder.Default
    private String timezone = "UTC";
    
    @Column(name = "locale", length = 10)
    @Builder.Default
    private String locale = "en_US";
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "updated_by")
    private String updatedBy;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * Enum for tenant status
     */
    public enum TenantStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        PENDING_SETUP
    }
    
    /**
     * Check if tenant is active
     */
    public boolean isActive() {
        return status == TenantStatus.ACTIVE;
    }
    
    /**
     * Get full domain with protocol
     */
    public String getFullDomain() {
        return "https://" + domain;
    }
    
    /**
     * Check if email domain matches tenant
     */
    public boolean isValidEmailDomain(String email) {
        if (email == null || !email.contains("@")) {
            return false;
        }
        String emailDomainPart = email.substring(email.lastIndexOf("@") + 1);
        return emailDomain.equalsIgnoreCase(emailDomainPart);
    }
}