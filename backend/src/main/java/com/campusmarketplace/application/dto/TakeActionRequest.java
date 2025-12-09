package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Report;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for taking action on a report
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TakeActionRequest {

    @NotNull(message = "Admin action is required")
    private Report.AdminAction action;

    @Size(max = 2000, message = "Admin notes must not exceed 2000 characters")
    private String adminNotes;
}

