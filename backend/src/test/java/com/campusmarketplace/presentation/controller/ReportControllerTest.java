package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CreateReportRequest;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.ReportResponse;
import com.campusmarketplace.application.dto.TakeActionRequest;
import com.campusmarketplace.application.service.ReportService;
import com.campusmarketplace.domain.entity.Report;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReportController.class)
@DisplayName("ReportController Unit Tests")
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReportService reportService;

    private ReportResponse reportResponse;
    private CreateReportRequest createRequest;
    private TakeActionRequest takeActionRequest;
    private PageResponse<ReportResponse> pageResponse;

    @BeforeEach
    void setUp() {
        reportResponse = ReportResponse.builder()
                .id(1L)
                .listingId(1L)
                .listingTitle("Test Listing")
                .reporterId(1L)
                .reporterName("Jane Reporter")
                .reporterEmail("reporter@test.edu")
                .reason(Report.ReportReason.FAKE_LISTING)
                .description("This listing seems fake")
                .status(Report.ReportStatus.PENDING)
                .build();

        createRequest = CreateReportRequest.builder()
                .listingId(1L)
                .reason(Report.ReportReason.FAKE_LISTING)
                .description("This listing seems fake")
                .build();

        takeActionRequest = TakeActionRequest.builder()
                .action(Report.AdminAction.REMOVE_LISTING)
                .adminNotes("Listing removed due to fake content")
                .build();

        List<ReportResponse> reports = Arrays.asList(reportResponse);
        pageResponse = PageResponse.<ReportResponse>builder()
                .content(reports)
                .pageNumber(0)
                .pageSize(20)
                .totalElements(1L)
                .totalPages(1)
                .last(true)
                .first(true)
                .build();
    }

    @Test
    @DisplayName("Should create report successfully")
    void testCreateReport() throws Exception {
        // Given
        when(reportService.createReport(any(CreateReportRequest.class))).thenReturn(reportResponse);

        // When/Then
        mockMvc.perform(post("/api/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.listingId").value(1L))
                .andExpect(jsonPath("$.reason").value("FAKE_LISTING"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(reportService).createReport(any(CreateReportRequest.class));
    }

    @Test
    @DisplayName("Should get all reports")
    void testGetAllReports() throws Exception {
        // Given
        when(reportService.getAllReports(0, 20)).thenReturn(pageResponse);

        // When/Then
        mockMvc.perform(get("/api/reports")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1L));

        verify(reportService).getAllReports(0, 20);
    }

    @Test
    @DisplayName("Should get report by ID")
    void testGetReportById() throws Exception {
        // Given
        when(reportService.getReportById(1L)).thenReturn(reportResponse);

        // When/Then
        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.listingId").value(1L))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(reportService).getReportById(1L);
    }

    @Test
    @DisplayName("Should resolve report")
    void testResolveReport() throws Exception {
        // Given
        ReportResponse resolvedResponse = ReportResponse.builder()
                .id(1L)
                .status(Report.ReportStatus.RESOLVED)
                .adminAction(Report.AdminAction.REMOVE_LISTING)
                .build();
        when(reportService.resolveReport(eq(1L), any(TakeActionRequest.class))).thenReturn(resolvedResponse);

        // When/Then
        mockMvc.perform(put("/api/reports/1/resolve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(takeActionRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.adminAction").value("REMOVE_LISTING"));

        verify(reportService).resolveReport(eq(1L), any(TakeActionRequest.class));
    }

    @Test
    @DisplayName("Should reject report")
    void testRejectReport() throws Exception {
        // Given
        ReportResponse rejectedResponse = ReportResponse.builder()
                .id(1L)
                .status(Report.ReportStatus.REJECTED)
                .build();
        when(reportService.rejectReport(eq(1L), anyString())).thenReturn(rejectedResponse);

        // When/Then
        mockMvc.perform(put("/api/reports/1/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"adminNotes\": \"No violation found\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("REJECTED"));

        verify(reportService).rejectReport(eq(1L), anyString());
    }

    @Test
    @DisplayName("Should get pending reports")
    void testGetPendingReports() throws Exception {
        // Given
        List<ReportResponse> pendingReports = Arrays.asList(reportResponse);
        when(reportService.getPendingReports()).thenReturn(pendingReports);

        // When/Then
        mockMvc.perform(get("/api/reports/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(reportService).getPendingReports();
    }

    @Test
    @DisplayName("Should take action on report")
    void testTakeAction() throws Exception {
        // Given
        ReportResponse actionResponse = ReportResponse.builder()
                .id(1L)
                .status(Report.ReportStatus.RESOLVED)
                .adminAction(Report.AdminAction.SUSPEND_USER)
                .build();
        when(reportService.takeAction(eq(1L), any(TakeActionRequest.class))).thenReturn(actionResponse);

        // When/Then
        mockMvc.perform(post("/api/reports/1/take-action")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(takeActionRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.adminAction").value("SUSPEND_USER"));

        verify(reportService).takeAction(eq(1L), any(TakeActionRequest.class));
    }

    @Test
    @DisplayName("Should return 400 for invalid request")
    void testCreateReportInvalidRequest() throws Exception {
        // Given
        CreateReportRequest invalidRequest = CreateReportRequest.builder()
                .listingId(null) // Missing required field
                .build();

        // When/Then
        mockMvc.perform(post("/api/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(reportService, never()).createReport(any());
    }
}

