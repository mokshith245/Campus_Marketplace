package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CreateListingRequest;
import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.UpdateListingRequest;
import com.campusmarketplace.application.service.ListingService;
import com.campusmarketplace.domain.entity.Listing;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ListingController.class)
@DisplayName("ListingController Unit Tests")
class ListingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ListingService listingService;

    private ListingResponse listingResponse;
    private CreateListingRequest createRequest;
    private PageResponse<ListingResponse> pageResponse;

    @BeforeEach
    void setUp() {
        listingResponse = ListingResponse.builder()
                .id(1L)
                .title("MacBook Pro 2023")
                .description("Excellent condition laptop")
                .price(new BigDecimal("1500.00"))
                .condition(Listing.ItemCondition.LIKE_NEW)
                .status(Listing.ListingStatus.AVAILABLE)
                .viewsCount(10)
                .favoritesCount(5)
                .createdAt(LocalDateTime.now())
                .build();

        createRequest = CreateListingRequest.builder()
                .title("MacBook Pro 2023")
                .description("Excellent condition laptop")
                .price(new BigDecimal("1500.00"))
                .condition(Listing.ItemCondition.LIKE_NEW)
                .categoryId(1L)
                .build();

        List<ListingResponse> listings = Arrays.asList(listingResponse);
        pageResponse = PageResponse.<ListingResponse>builder()
                .content(listings)
                .pageNumber(0)
                .pageSize(20)
                .totalElements(1L)
                .totalPages(1)
                .last(true)
                .first(true)
                .build();
    }

    @Test
    @DisplayName("GET /api/listings - Should return all listings")
    void testGetAllListings() throws Exception {
        // Given
        when(listingService.getAllListings(any(), any(), any(), any(), any(), any(), any(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/api/listings")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].title").value("MacBook Pro 2023"));

        verify(listingService).getAllListings(any(), any(), any(), any(), any(), any(), any(), anyString(), anyString(), anyInt(), anyInt());
    }

    @Test
    @DisplayName("GET /api/listings/{id} - Should return listing by ID")
    void testGetListingById() throws Exception {
        // Given
        when(listingService.getListingById(1L)).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(get("/api/listings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("MacBook Pro 2023"))
                .andExpect(jsonPath("$.price").value(1500.00));

        verify(listingService).getListingById(1L);
    }

    @Test
    @DisplayName("POST /api/listings - Should create listing")
    void testCreateListing() throws Exception {
        // Given
        when(listingService.createListing(any(CreateListingRequest.class))).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("MacBook Pro 2023"));

        verify(listingService).createListing(any(CreateListingRequest.class));
    }

    @Test
    @DisplayName("PUT /api/listings/{id} - Should update listing")
    void testUpdateListing() throws Exception {
        // Given
        UpdateListingRequest request = UpdateListingRequest.builder()
                .title("Updated Title")
                .price(new BigDecimal("1200.00"))
                .build();
        when(listingService.updateListing(eq(1L), any(UpdateListingRequest.class))).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(put("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(listingService).updateListing(eq(1L), any(UpdateListingRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/listings/{id} - Should delete listing")
    void testDeleteListing() throws Exception {
        // Given
        doNothing().when(listingService).deleteListing(1L);

        // When & Then
        mockMvc.perform(delete("/api/listings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Listing deleted successfully"));

        verify(listingService).deleteListing(1L);
    }

    @Test
    @DisplayName("POST /api/listings/{id}/images - Should upload images")
    void testUploadListingImages() throws Exception {
        // Given
        List<String> images = Arrays.asList("image1.jpg", "image2.jpg");
        when(listingService.uploadListingImages(eq(1L), anyList())).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(post("/api/listings/1/images")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(images)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(listingService).uploadListingImages(eq(1L), anyList());
    }

    @Test
    @DisplayName("DELETE /api/listings/{id}/images/{imageUrl} - Should delete image")
    void testDeleteListingImage() throws Exception {
        // Given
        when(listingService.deleteListingImage(1L, "image1.jpg")).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(delete("/api/listings/1/images/image1.jpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(listingService).deleteListingImage(1L, "image1.jpg");
    }

    @Test
    @DisplayName("PUT /api/listings/{id}/images/{imageUrl}/primary - Should set primary image")
    void testSetPrimaryImage() throws Exception {
        // Given
        when(listingService.setPrimaryImage(1L, "image1.jpg")).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(put("/api/listings/1/images/image1.jpg/primary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(listingService).setPrimaryImage(1L, "image1.jpg");
    }

    @Test
    @DisplayName("POST /api/listings/{id}/sold - Should mark as sold")
    void testMarkAsSold() throws Exception {
        // Given
        when(listingService.markAsSold(1L)).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(post("/api/listings/1/sold"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(listingService).markAsSold(1L);
    }

    @Test
    @DisplayName("POST /api/listings/{id}/reactivate - Should reactivate listing")
    void testReactivateListing() throws Exception {
        // Given
        when(listingService.reactivateListing(1L)).thenReturn(listingResponse);

        // When & Then
        mockMvc.perform(post("/api/listings/1/reactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(listingService).reactivateListing(1L);
    }

    @Test
    @DisplayName("GET /api/listings/my-listings - Should get user's listings")
    void testGetMyListings() throws Exception {
        // Given
        when(listingService.getMyListings(0, 20)).thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/api/listings/my-listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L));

        verify(listingService).getMyListings(0, 20);
    }
}

