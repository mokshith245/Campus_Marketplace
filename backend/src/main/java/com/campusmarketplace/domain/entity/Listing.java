package com.campusmarketplace.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Listing entity (maps to products table)
 * Represents a marketplace listing/item for sale
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_listing_seller_id", columnList = "seller_id"),
    @Index(name = "idx_listing_category_id", columnList = "category_id"),
    @Index(name = "idx_listing_status", columnList = "status"),
    @Index(name = "idx_listing_price", columnList = "price"),
    @Index(name = "idx_listing_created_at", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemCondition condition;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private ListingStatus status = ListingStatus.AVAILABLE;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> images = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @Column(length = 255)
    private String location;

    @Column(name = "views_count")
    @Builder.Default
    private Integer viewsCount = 0;

    @Column(name = "favorites_count")
    @Builder.Default
    private Integer favoritesCount = 0;

    @Column(name = "is_negotiable")
    @Builder.Default
    private Boolean isNegotiable = true;

    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "sold_at")
    private LocalDateTime soldAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Full-text search vector (managed by database trigger)
    // Excluded from Hibernate queries due to tsvector type incompatibility
    @Transient
    private String searchVector;

    // Helper methods
    public boolean isActive() {
        return status == ListingStatus.AVAILABLE;
    }

    public boolean isPendingApproval() {
        return status == ListingStatus.PENDING_APPROVAL;
    }

    public boolean isApproved() {
        return status == ListingStatus.AVAILABLE;
    }

    public boolean isRejected() {
        return status == ListingStatus.REJECTED;
    }

    public boolean isSold() {
        return status == ListingStatus.SOLD;
    }

    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    public void incrementViews() {
        this.viewsCount = (this.viewsCount == null ? 0 : this.viewsCount) + 1;
    }

    public void incrementFavorites() {
        this.favoritesCount = (this.favoritesCount == null ? 0 : this.favoritesCount) + 1;
    }

    public void decrementFavorites() {
        this.favoritesCount = Math.max(0, (this.favoritesCount == null ? 0 : this.favoritesCount) - 1);
    }

    public String getPrimaryImage() {
        return images != null && !images.isEmpty() ? images.get(0) : null;
    }

    /**
     * Item condition enum
     */
    public enum ItemCondition {
        NEW,
        LIKE_NEW,
        GOOD,
        FAIR,
        POOR
    }

    /**
     * Listing status enum
     */
    public enum ListingStatus {
        PENDING_APPROVAL,  // Awaiting admin approval
        AVAILABLE,         // Approved and available for sale
        SOLD,
        RESERVED,
        DELETED,
        EXPIRED,
        REJECTED           // Rejected by admin
    }
}

