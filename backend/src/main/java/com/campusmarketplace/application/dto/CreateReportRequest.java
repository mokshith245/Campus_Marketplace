package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Report;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a report
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReportRequest {

    @NotNull(message = "Listing ID is required")
    private Long listingId;

    @NotNull(message = "Reason is required")
    private Report.ReportReason reason;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
}

