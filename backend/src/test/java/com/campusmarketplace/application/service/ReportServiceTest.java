package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CreateReportRequest;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.ReportResponse;
import com.campusmarketplace.application.dto.TakeActionRequest;
import com.campusmarketplace.application.mapper.ReportMapper;
import com.campusmarketplace.domain.entity.*;
import com.campusmarketplace.domain.repository.ListingRepository;
import com.campusmarketplace.domain.repository.ReportRepository;
import com.campusmarketplace.domain.repository.UserRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportService Unit Tests")
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReportMapper reportMapper;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private ReportService reportService;

    private User testReporter;
    private User testSeller;
    private User testAdmin;
    private Listing testListing;
    private Report testReport;
    private ReportResponse reportResponse;
    private CreateReportRequest createRequest;

    @BeforeEach
    void setUp() {
        testReporter = User.builder()
                .id(1L)
                .email("reporter@test.edu")
                .firstName("Jane")
                .lastName("Reporter")
                .role(UserRole.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        testSeller = User.builder()
                .id(2L)
                .email("seller@test.edu")
                .firstName("John")
                .lastName("Seller")
                .role(UserRole.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        testAdmin = User.builder()
                .id(3L)
                .email("admin@test.edu")
                .firstName("Admin")
                .lastName("User")
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        Category testCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .build();

        testListing = Listing.builder()
                .id(1L)
                .title("Test Listing")
                .description("Test Description")
                .price(new BigDecimal("100.00"))
                .condition(Listing.ItemCondition.GOOD)
                .status(Listing.ListingStatus.AVAILABLE)
                .seller(testSeller)
                .category(testCategory)
                .build();

        testReport = Report.builder()
                .id(1L)
                .listing(testListing)
                .reporter(testReporter)
                .reason(Report.ReportReason.FAKE_LISTING)
                .description("This listing seems fake")
                .status(Report.ReportStatus.PENDING)
                .build();

        reportResponse = ReportResponse.builder()
                .id(1L)
                .listingId(1L)
                .listingTitle("Test Listing")
                .reporterId(1L)
                .reporterName("Jane Reporter")
                .reason(Report.ReportReason.FAKE_LISTING)
                .status(Report.ReportStatus.PENDING)
                .build();

        createRequest = CreateReportRequest.builder()
                .listingId(1L)
                .reason(Report.ReportReason.FAKE_LISTING)
                .description("This listing seems fake")
                .build();
    }

    @Test
    @DisplayName("Should create report successfully")
    void testCreateReport() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testReporter);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(reportRepository.existsByListingIdAndReporterId(1L, 1L)).thenReturn(false);
        when(reportRepository.save(any(Report.class))).thenReturn(testReport);
        when(reportMapper.toReportResponse(any(Report.class))).thenReturn(reportResponse);

        // When
        ReportResponse result = reportService.createReport(createRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(reportRepository).save(any(Report.class));
        verify(reportRepository).existsByListingIdAndReporterId(1L, 1L);
    }

    @Test
    @DisplayName("Should throw exception when listing not found")
    void testCreateReportListingNotFound() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testReporter);
        when(listingRepository.findById(1L)).thenReturn(Optional.empty());

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            reportService.createReport(createRequest);
        });
        assertTrue(exception.getMessage().contains("Listing not found"));
        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    @DisplayName("Should throw exception when user reports own listing")
    void testCreateReportOwnListing() {
        // Given
        testListing.setSeller(testReporter); // Reporter is also the seller
        when(securityContextHelper.getCurrentUser()).thenReturn(testReporter);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            reportService.createReport(createRequest);
        });
        assertTrue(exception.getMessage().contains("cannot report your own listing"));
        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    @DisplayName("Should throw exception when duplicate report")
    void testCreateReportDuplicate() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testReporter);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(reportRepository.existsByListingIdAndReporterId(1L, 1L)).thenReturn(true);

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            reportService.createReport(createRequest);
        });
        assertTrue(exception.getMessage().contains("already reported"));
        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    @DisplayName("Should get all reports")
    void testGetAllReports() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Report> reportPage = new PageImpl<>(Arrays.asList(testReport), pageable, 1);
        when(securityContextHelper.getCurrentUser()).thenReturn(testAdmin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(reportRepository.findAllByOrderByCreatedAtDesc(pageable)).thenReturn(reportPage);
        when(reportMapper.toReportResponse(any(Report.class))).thenReturn(reportResponse);

        // When
        PageResponse<ReportResponse> result = reportService.getAllReports(0, 20);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(securityContextHelper).requireAdmin();
    }

    @Test
    @DisplayName("Should get report by ID")
    void testGetReportById() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testAdmin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(reportRepository.findById(1L)).thenReturn(Optional.of(testReport));
        when(reportMapper.toReportResponse(testReport)).thenReturn(reportResponse);

        // When
        ReportResponse result = reportService.getReportById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(securityContextHelper).requireAdmin();
    }

    @Test
    @DisplayName("Should resolve report")
    void testResolveReport() {
        // Given
        TakeActionRequest actionRequest = TakeActionRequest.builder()
                .action(Report.AdminAction.REMOVE_LISTING)
                .adminNotes("Listing removed due to fake content")
                .build();

        when(securityContextHelper.getCurrentUser()).thenReturn(testAdmin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(reportRepository.findById(1L)).thenReturn(Optional.of(testReport));
        when(reportRepository.save(any(Report.class))).thenReturn(testReport);
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(reportMapper.toReportResponse(any(Report.class))).thenReturn(reportResponse);

        // When
        ReportResponse result = reportService.resolveReport(1L, actionRequest);

        // Then
        assertNotNull(result);
        assertEquals(Report.ReportStatus.RESOLVED, testReport.getStatus());
        assertEquals(Report.AdminAction.REMOVE_LISTING, testReport.getAdminAction());
        verify(reportRepository).save(testReport);
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should reject report")
    void testRejectReport() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testAdmin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(reportRepository.findById(1L)).thenReturn(Optional.of(testReport));
        when(reportRepository.save(any(Report.class))).thenReturn(testReport);
        when(reportMapper.toReportResponse(any(Report.class))).thenReturn(reportResponse);

        // When
        ReportResponse result = reportService.rejectReport(1L, "No violation found");

        // Then
        assertNotNull(result);
        assertEquals(Report.ReportStatus.REJECTED, testReport.getStatus());
        verify(reportRepository).save(testReport);
    }

    @Test
    @DisplayName("Should get pending reports")
    void testGetPendingReports() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testAdmin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(reportRepository.findAllPending()).thenReturn(Arrays.asList(testReport));
        when(reportMapper.toReportResponse(any(Report.class))).thenReturn(reportResponse);

        // When
        List<ReportResponse> result = reportService.getPendingReports();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(securityContextHelper).requireAdmin();
    }

    @Test
    @DisplayName("Should throw exception when resolving already processed report")
    void testResolveAlreadyProcessedReport() {
        // Given
        testReport.setStatus(Report.ReportStatus.RESOLVED);
        TakeActionRequest actionRequest = TakeActionRequest.builder()
                .action(Report.AdminAction.NO_ACTION)
                .build();

        when(securityContextHelper.getCurrentUser()).thenReturn(testAdmin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(reportRepository.findById(1L)).thenReturn(Optional.of(testReport));

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            reportService.resolveReport(1L, actionRequest);
        });
        assertTrue(exception.getMessage().contains("already been processed"));
        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    @DisplayName("Should execute suspend user action")
    void testSuspendUserAction() {
        // Given
        TakeActionRequest actionRequest = TakeActionRequest.builder()
                .action(Report.AdminAction.SUSPEND_USER)
                .adminNotes("User suspended")
                .build();

        when(securityContextHelper.getCurrentUser()).thenReturn(testAdmin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(reportRepository.findById(1L)).thenReturn(Optional.of(testReport));
        when(reportRepository.save(any(Report.class))).thenReturn(testReport);
        when(userRepository.save(any(User.class))).thenReturn(testSeller);
        when(reportMapper.toReportResponse(any(Report.class))).thenReturn(reportResponse);

        // When
        ReportResponse result = reportService.resolveReport(1L, actionRequest);

        // Then
        assertNotNull(result);
        assertEquals(UserStatus.SUSPENDED, testSeller.getStatus());
        verify(userRepository).save(testSeller);
    }
}

