package com.campusmarketplace.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Report entity for reporting listings
 * One report per user per listing (enforced by unique constraint)
 */
@Entity
@Table(name = "reports", indexes = {
    @Index(name = "idx_reports_product_id", columnList = "product_id"),
    @Index(name = "idx_reports_reporter_id", columnList = "reporter_id"),
    @Index(name = "idx_reports_status", columnList = "status"),
    @Index(name = "idx_reports_admin_id", columnList = "admin_id"),
    @Index(name = "idx_reports_created_at", columnList = "created_at")
}, uniqueConstraints = {
    @UniqueConstraint(name = "reports_listing_reporter_unique", columnNames = {"product_id", "reporter_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Listing listing;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ReportReason reason;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ReportStatus status = ReportStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Enumerated(EnumType.STRING)
    @Column(name = "admin_action", length = 50)
    private AdminAction adminAction;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Report reason enum
     */
    public enum ReportReason {
        INAPPROPRIATE_CONTENT,
        FAKE_LISTING,
        SPAM,
        FRAUD,
        HARASSMENT,
        PROHIBITED_ITEM,
        OTHER
    }

    /**
     * Report status enum
     */
    public enum ReportStatus {
        PENDING,
        RESOLVED,
        REJECTED
    }

    /**
     * Admin action enum
     */
    public enum AdminAction {
        REMOVE_LISTING,
        WARN_USER,
        SUSPEND_USER,
        BAN_USER,
        NO_ACTION
    }

    /**
     * Helper methods
     */
    public boolean isPending() {
        return status == ReportStatus.PENDING;
    }

    public boolean isResolved() {
        return status == ReportStatus.RESOLVED;
    }

    public boolean isRejected() {
        return status == ReportStatus.REJECTED;
    }

    public void markAsResolved(User admin, AdminAction action, String notes) {
        this.status = ReportStatus.RESOLVED;
        this.admin = admin;
        this.adminAction = action;
        this.adminNotes = notes;
        this.resolvedAt = LocalDateTime.now();
    }

    public void markAsRejected(User admin, String notes) {
        this.status = ReportStatus.REJECTED;
        this.admin = admin;
        this.adminAction = AdminAction.NO_ACTION;
        this.adminNotes = notes;
        this.resolvedAt = LocalDateTime.now();
    }
}

