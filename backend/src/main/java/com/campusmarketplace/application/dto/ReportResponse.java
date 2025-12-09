package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Report;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for report
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {

    private Long id;
    private Long listingId;
    private String listingTitle;
    private Long reporterId;
    private String reporterName;
    private String reporterEmail;
    private Report.ReportReason reason;
    private String description;
    private Report.ReportStatus status;
    private Long adminId;
    private String adminName;
    private String adminNotes;
    private Report.AdminAction adminAction;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

