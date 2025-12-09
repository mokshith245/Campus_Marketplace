package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    // Find by listing and reporter (for duplicate check)
    Optional<Report> findByListingIdAndReporterId(Long listingId, Long reporterId);

    // Check if report exists
    boolean existsByListingIdAndReporterId(Long listingId, Long reporterId);

    // Find all reports by status
    Page<Report> findByStatusOrderByCreatedAtDesc(Report.ReportStatus status, Pageable pageable);

    // Find all pending reports
    @Query("SELECT r FROM Report r WHERE r.status = 'PENDING' ORDER BY r.createdAt DESC")
    List<Report> findAllPending();

    // Find reports by listing
    List<Report> findByListingIdOrderByCreatedAtDesc(Long listingId);

    // Find reports by reporter
    Page<Report> findByReporterIdOrderByCreatedAtDesc(Long reporterId, Pageable pageable);

    // Find reports by admin
    Page<Report> findByAdminIdOrderByResolvedAtDesc(Long adminId, Pageable pageable);

    // Count reports by status
    long countByStatus(Report.ReportStatus status);

    // Find all reports with pagination and sorting
    Page<Report> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Find reports by listing with pagination
    Page<Report> findByListingIdOrderByCreatedAtDesc(Long listingId, Pageable pageable);
}

