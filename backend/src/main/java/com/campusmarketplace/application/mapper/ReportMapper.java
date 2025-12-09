package com.campusmarketplace.application.mapper;

import com.campusmarketplace.application.dto.ReportResponse;
import com.campusmarketplace.domain.entity.Report;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ReportMapper {

    /**
     * Convert Report entity to ReportResponse DTO
     */
    public ReportResponse toReportResponse(Report report) {
        if (report == null) {
            return null;
        }

        ReportResponse.ReportResponseBuilder builder = ReportResponse.builder()
                .id(report.getId())
                .reason(report.getReason())
                .description(report.getDescription())
                .status(report.getStatus())
                .adminNotes(report.getAdminNotes())
                .adminAction(report.getAdminAction())
                .resolvedAt(report.getResolvedAt())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt());

        // Set listing information
        if (report.getListing() != null) {
            builder.listingId(report.getListing().getId())
                   .listingTitle(report.getListing().getTitle());
        }

        // Set reporter information
        if (report.getReporter() != null) {
            builder.reporterId(report.getReporter().getId())
                   .reporterName(report.getReporter().getFullName())
                   .reporterEmail(report.getReporter().getEmail());
        }

        // Set admin information
        if (report.getAdmin() != null) {
            builder.adminId(report.getAdmin().getId())
                   .adminName(report.getAdmin().getFullName());
        }

        return builder.build();
    }

    /**
     * Convert list of reports to list of responses
     */
    public List<ReportResponse> toReportResponseList(List<Report> reports) {
        if (reports == null) {
            return List.of();
        }
        return reports.stream()
                .map(this::toReportResponse)
                .collect(Collectors.toList());
    }
}

