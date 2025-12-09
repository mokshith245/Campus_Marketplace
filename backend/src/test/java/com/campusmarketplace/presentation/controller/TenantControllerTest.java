package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CreateTenantRequest;
import com.campusmarketplace.application.dto.TenantResponse;
import com.campusmarketplace.application.service.TenantService;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TenantController.class)
@DisplayName("TenantController Unit Tests")
class TenantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TenantService tenantService;

    private TenantResponse tenantResponse;
    private CreateTenantRequest createRequest;

    @BeforeEach
    void setUp() {
        tenantResponse = TenantResponse.builder()
                .id(1L)
                .tenantId("testuniversity")
                .universityName("Test University")
                .domain("testuniversity.campusmarket.com")
                .emailDomain("testuniversity.edu")
                .build();

        createRequest = CreateTenantRequest.builder()
                .tenantId("testuniversity")
                .universityName("Test University")
                .domain("testuniversity.campusmarket.com")
                .emailDomain("testuniversity.edu")
                .adminEmail("admin@testuniversity.edu")
                .build();
    }

    @Test
    @DisplayName("POST /tenants - Should create tenant")
    void testCreateTenant() throws Exception {
        // Given
        when(tenantService.createTenant(any(CreateTenantRequest.class))).thenReturn(tenantResponse);

        // When & Then
        mockMvc.perform(post("/tenants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenantId").value("testuniversity"))
                .andExpect(jsonPath("$.universityName").value("Test University"));

        verify(tenantService).createTenant(any(CreateTenantRequest.class));
    }

    @Test
    @DisplayName("GET /tenants/{tenantId} - Should get tenant by ID")
    void testGetTenant() throws Exception {
        // Given
        when(tenantService.getTenant("testuniversity")).thenReturn(Optional.of(tenantResponse));

        // When & Then
        mockMvc.perform(get("/tenants/testuniversity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value("testuniversity"));

        verify(tenantService).getTenant("testuniversity");
    }

    @Test
    @DisplayName("GET /tenants/{tenantId} - Should return 404 when not found")
    void testGetTenantNotFound() throws Exception {
        // Given
        when(tenantService.getTenant("nonexistent")).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/tenants/nonexistent"))
                .andExpect(status().isNotFound());

        verify(tenantService).getTenant("nonexistent");
    }

    @Test
    @DisplayName("GET /tenants - Should get all tenants")
    void testGetAllTenants() throws Exception {
        // Given
        List<TenantResponse> tenants = Arrays.asList(tenantResponse);
        when(tenantService.getAllTenants()).thenReturn(tenants);

        // When & Then
        mockMvc.perform(get("/tenants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].tenantId").value("testuniversity"));

        verify(tenantService).getAllTenants();
    }
}

