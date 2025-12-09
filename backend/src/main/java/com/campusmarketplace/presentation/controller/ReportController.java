package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CreateReportRequest;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.ReportResponse;
import com.campusmarketplace.application.dto.TakeActionRequest;
import com.campusmarketplace.application.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@Tag(name = "Report Management", description = "APIs for reporting listings and moderation")
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    @Operation(summary = "Report a listing", description = "Create a new report for a listing (Authenticated users)")
    public ResponseEntity<ReportResponse> createReport(
            @Valid @RequestBody CreateReportRequest request
    ) {
        ReportResponse report = reportService.createReport(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(report);
    }

    @GetMapping
    @Operation(summary = "Get all reports", description = "Get all reports with pagination (Admin only)")
    public ResponseEntity<PageResponse<ReportResponse>> getAllReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResponse<ReportResponse> reports = reportService.getAllReports(page, size);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get report details", description = "Get report details by ID (Admin only)")
    public ResponseEntity<ReportResponse> getReportById(@PathVariable Long id) {
        ReportResponse report = reportService.getReportById(id);
        return ResponseEntity.ok(report);
    }

    @PutMapping("/{id}/resolve")
    @Operation(summary = "Resolve report", description = "Resolve a report and take action (Admin only)")
    public ResponseEntity<ReportResponse> resolveReport(
            @PathVariable Long id,
            @Valid @RequestBody TakeActionRequest request
    ) {
        ReportResponse report = reportService.resolveReport(id, request);
        return ResponseEntity.ok(report);
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Reject report", description = "Reject a report as invalid (Admin only)")
    public ResponseEntity<ReportResponse> rejectReport(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> request
    ) {
        String adminNotes = request != null ? request.get("adminNotes") : null;
        ReportResponse report = reportService.rejectReport(id, adminNotes);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/pending")
    @Operation(summary = "Get pending reports", description = "Get all pending reports (Admin only)")
    public ResponseEntity<List<ReportResponse>> getPendingReports() {
        List<ReportResponse> reports = reportService.getPendingReports();
        return ResponseEntity.ok(reports);
    }

    @PostMapping("/{id}/take-action")
    @Operation(summary = "Take action on reported listing", description = "Take action on a reported listing (Admin only)")
    public ResponseEntity<ReportResponse> takeAction(
            @PathVariable Long id,
            @Valid @RequestBody TakeActionRequest request
    ) {
        ReportResponse report = reportService.takeAction(id, request);
        return ResponseEntity.ok(report);
    }
}

