package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CreateReportRequest;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.ReportResponse;
import com.campusmarketplace.application.dto.TakeActionRequest;
import com.campusmarketplace.application.mapper.ReportMapper;
import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.entity.Report;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.repository.ListingRepository;
import com.campusmarketplace.domain.repository.ReportRepository;
import com.campusmarketplace.domain.repository.UserRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing reports
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReportRepository reportRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ReportMapper reportMapper;
    private final SecurityContextHelper securityContextHelper;

    /**
     * Create a new report (Authenticated users)
     */
    @Transactional
    public ReportResponse createReport(CreateReportRequest request) {
        User currentUser = securityContextHelper.getCurrentUser();

        // Verify listing exists
        Listing listing = listingRepository.findById(request.getListingId())
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + request.getListingId()));

        // Prevent users from reporting their own listings
        if (listing.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You cannot report your own listing");
        }

        // Check if user has already reported this listing
        if (reportRepository.existsByListingIdAndReporterId(request.getListingId(), currentUser.getId())) {
            throw new RuntimeException("You have already reported this listing");
        }

        // Create report
        Report report = Report.builder()
                .listing(listing)
                .reporter(currentUser)
                .reason(request.getReason())
                .description(request.getDescription())
                .status(Report.ReportStatus.PENDING)
                .build();

        report = reportRepository.save(report);
        log.info("Report created: {} for listing: {} by user: {}", 
                report.getId(), listing.getId(), currentUser.getId());

        return reportMapper.toReportResponse(report);
    }

    /**
     * Get all reports (Admin only)
     */
    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> getAllReports(int page, int size) {
        securityContextHelper.requireAdmin();

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Report> reportPage = reportRepository.findAllByOrderByCreatedAtDesc(pageable);

        List<ReportResponse> reports = reportPage.getContent().stream()
                .map(reportMapper::toReportResponse)
                .collect(Collectors.toList());

        return PageResponse.<ReportResponse>builder()
                .content(reports)
                .pageNumber(reportPage.getNumber())
                .pageSize(reportPage.getSize())
                .totalElements(reportPage.getTotalElements())
                .totalPages(reportPage.getTotalPages())
                .last(reportPage.isLast())
                .first(reportPage.isFirst())
                .build();
    }

    /**
     * Get report by ID (Admin only)
     */
    @Transactional(readOnly = true)
    public ReportResponse getReportById(Long id) {
        securityContextHelper.requireAdmin();

        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found with id: " + id));

        return reportMapper.toReportResponse(report);
    }

    /**
     * Resolve a report (Admin only)
     */
    @Transactional
    public ReportResponse resolveReport(Long id, TakeActionRequest request) {
        User admin = securityContextHelper.getCurrentUser();
        securityContextHelper.requireAdmin();

        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found with id: " + id));

        if (report.isResolved() || report.isRejected()) {
            throw new RuntimeException("Report has already been processed");
        }

        // Execute admin action
        executeAdminAction(report, request.getAction(), admin);

        // Mark as resolved
        report.markAsResolved(admin, request.getAction(), request.getAdminNotes());
        report = reportRepository.save(report);

        log.info("Report {} resolved by admin {} with action: {}", 
                report.getId(), admin.getId(), request.getAction());

        return reportMapper.toReportResponse(report);
    }

    /**
     * Reject a report (Admin only)
     */
    @Transactional
    public ReportResponse rejectReport(Long id, String adminNotes) {
        User admin = securityContextHelper.getCurrentUser();
        securityContextHelper.requireAdmin();

        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found with id: " + id));

        if (report.isResolved() || report.isRejected()) {
            throw new RuntimeException("Report has already been processed");
        }

        report.markAsRejected(admin, adminNotes);
        report = reportRepository.save(report);

        log.info("Report {} rejected by admin {}", report.getId(), admin.getId());

        return reportMapper.toReportResponse(report);
    }

    /**
     * Get all pending reports (Admin only)
     */
    @Transactional(readOnly = true)
    public List<ReportResponse> getPendingReports() {
        securityContextHelper.requireAdmin();

        List<Report> pendingReports = reportRepository.findAllPending();

        return pendingReports.stream()
                .map(reportMapper::toReportResponse)
                .collect(Collectors.toList());
    }

    /**
     * Take action on a reported listing (Admin only)
     */
    @Transactional
    public ReportResponse takeAction(Long id, TakeActionRequest request) {
        return resolveReport(id, request);
    }

    /**
     * Execute admin action on listing/user
     */
    private void executeAdminAction(Report report, Report.AdminAction action, User admin) {
        Listing listing = report.getListing();
        User seller = listing.getSeller();

        switch (action) {
            case REMOVE_LISTING:
                listing.setStatus(Listing.ListingStatus.DELETED);
                listingRepository.save(listing);
                log.info("Listing {} removed by admin {} due to report {}", 
                        listing.getId(), admin.getId(), report.getId());
                break;

            case WARN_USER:
                // TODO: Send warning email/notification to seller
                log.info("Warning sent to user {} by admin {} due to report {}", 
                        seller.getId(), admin.getId(), report.getId());
                break;

            case SUSPEND_USER:
                seller.setStatus(com.campusmarketplace.domain.entity.UserStatus.SUSPENDED);
                userRepository.save(seller);
                log.info("User {} suspended by admin {} due to report {}", 
                        seller.getId(), admin.getId(), report.getId());
                break;

            case BAN_USER:
                seller.setStatus(com.campusmarketplace.domain.entity.UserStatus.SUSPENDED);
                userRepository.save(seller);
                // TODO: Add permanent ban flag or separate status if needed
                log.info("User {} banned by admin {} due to report {}", 
                        seller.getId(), admin.getId(), report.getId());
                break;

            case NO_ACTION:
                log.info("No action taken on report {} by admin {}", report.getId(), admin.getId());
                break;

            default:
                log.warn("Unknown admin action: {} for report {}", action, report.getId());
        }
    }
}

