package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CreateTenantRequest;
import com.campusmarketplace.application.dto.TenantResponse;
import com.campusmarketplace.application.mapper.TenantMapper;
import com.campusmarketplace.config.FlywayConfig;
import com.campusmarketplace.config.MultiTenantDataSourceConfig;
import com.campusmarketplace.domain.entity.Tenant;
import com.campusmarketplace.domain.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TenantService Unit Tests")
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private TenantMapper tenantMapper;

    @Mock
    private MultiTenantDataSourceConfig dataSourceConfig;

    @Mock
    private FlywayConfig flywayConfig;

    @InjectMocks
    private TenantService tenantService;

    private Tenant testTenant;
    private TenantResponse tenantResponse;
    private CreateTenantRequest createRequest;

    @BeforeEach
    void setUp() {
        testTenant = Tenant.builder()
                .id(1L)
                .tenantId("testuniversity")
                .universityName("Test University")
                .domain("testuniversity.campusmarket.com")
                .emailDomain("testuniversity.edu")
                .status(Tenant.TenantStatus.ACTIVE)
                .build();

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
    @DisplayName("Should throw exception when tenant ID already exists")
    void testCreateTenantDuplicateId() {
        // Given
        when(tenantRepository.existsByTenantId("testuniversity")).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            tenantService.createTenant(createRequest);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(tenantRepository).existsByTenantId("testuniversity");
        verify(tenantRepository, never()).save(any(Tenant.class));
    }

    @Test
    @DisplayName("Should throw exception when domain already exists")
    void testCreateTenantDuplicateDomain() {
        // Given
        when(tenantRepository.existsByTenantId("testuniversity")).thenReturn(false);
        when(tenantRepository.existsByDomain("testuniversity.campusmarket.com")).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            tenantService.createTenant(createRequest);
        });

        assertTrue(exception.getMessage().contains("Domain"));
        verify(tenantRepository).existsByTenantId("testuniversity");
        verify(tenantRepository).existsByDomain("testuniversity.campusmarket.com");
    }

    @Test
    @DisplayName("Should get tenant by ID")
    void testGetTenant() {
        // Given
        when(tenantRepository.findByTenantId("testuniversity")).thenReturn(Optional.of(testTenant));
        when(tenantMapper.toResponse(testTenant)).thenReturn(tenantResponse);

        // When
        Optional<TenantResponse> result = tenantService.getTenant("testuniversity");

        // Then
        assertTrue(result.isPresent());
        assertEquals("testuniversity", result.get().getTenantId());
        verify(tenantRepository).findByTenantId("testuniversity");
    }

    @Test
    @DisplayName("Should return empty when tenant not found")
    void testGetTenantNotFound() {
        // Given
        when(tenantRepository.findByTenantId("nonexistent")).thenReturn(Optional.empty());

        // When
        Optional<TenantResponse> result = tenantService.getTenant("nonexistent");

        // Then
        assertFalse(result.isPresent());
        verify(tenantRepository).findByTenantId("nonexistent");
    }

    @Test
    @DisplayName("Should get all tenants")
    void testGetAllTenants() {
        // Given
        List<Tenant> tenants = Arrays.asList(testTenant);
        List<TenantResponse> responses = Arrays.asList(tenantResponse);
        when(tenantRepository.findAll()).thenReturn(tenants);
        when(tenantMapper.toResponseList(tenants)).thenReturn(responses);

        // When
        List<TenantResponse> result = tenantService.getAllTenants();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tenantRepository).findAll();
    }

    @Test
    @DisplayName("Should get active tenants only")
    void testGetActiveTenants() {
        // Given
        List<Tenant> tenants = Arrays.asList(testTenant);
        List<TenantResponse> responses = Arrays.asList(tenantResponse);
        when(tenantRepository.findByStatus(Tenant.TenantStatus.ACTIVE)).thenReturn(tenants);
        when(tenantMapper.toResponseList(tenants)).thenReturn(responses);

        // When
        List<TenantResponse> result = tenantService.getActiveTenants();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tenantRepository).findByStatus(Tenant.TenantStatus.ACTIVE);
    }
}

