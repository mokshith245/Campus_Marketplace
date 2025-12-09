package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.FavoriteResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.service.FavoriteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FavoriteController.class)
@DisplayName("FavoriteController Unit Tests")
class FavoriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FavoriteService favoriteService;

    private FavoriteResponse testFavoriteResponse;
    private PageResponse<FavoriteResponse> testPageResponse;

    @BeforeEach
    void setUp() {
        testFavoriteResponse = FavoriteResponse.builder()
                .id(1L)
                .userId(1L)
                .listingId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        List<FavoriteResponse> favorites = Arrays.asList(testFavoriteResponse);
        testPageResponse = PageResponse.<FavoriteResponse>builder()
                .content(favorites)
                .pageNumber(0)
                .pageSize(20)
                .totalElements(1L)
                .totalPages(1)
                .last(true)
                .first(true)
                .build();
    }

    @Test
    @DisplayName("GET /api/favorites - Should return user's favorites")
    void testGetUserFavorites() throws Exception {
        // Given
        when(favoriteService.getUserFavorites(0, 20)).thenReturn(testPageResponse);

        // When & Then
        mockMvc.perform(get("/api/favorites")
                        .param("page", "0")
                        .param("size", "20")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].listingId").value(100L))
                .andExpect(jsonPath("$.totalElements").value(1L));

        verify(favoriteService).getUserFavorites(0, 20);
    }

    @Test
    @DisplayName("GET /api/favorites - Should use default pagination")
    void testGetUserFavoritesDefaultPagination() throws Exception {
        // Given
        when(favoriteService.getUserFavorites(0, 20)).thenReturn(testPageResponse);

        // When & Then
        mockMvc.perform(get("/api/favorites")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(favoriteService).getUserFavorites(0, 20);
    }

    @Test
    @DisplayName("POST /api/favorites/{listingId} - Should add favorite")
    void testAddFavorite() throws Exception {
        // Given
        when(favoriteService.addFavorite(100L)).thenReturn(testFavoriteResponse);

        // When & Then
        mockMvc.perform(post("/api/favorites/100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.listingId").value(100L));

        verify(favoriteService).addFavorite(100L);
    }

    @Test
    @DisplayName("DELETE /api/favorites/{listingId} - Should remove favorite")
    void testRemoveFavorite() throws Exception {
        // Given
        doNothing().when(favoriteService).removeFavorite(100L);

        // When & Then
        mockMvc.perform(delete("/api/favorites/100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Favorite removed successfully"));

        verify(favoriteService).removeFavorite(100L);
    }

    @Test
    @DisplayName("GET /api/favorites/check/{listingId} - Should check if favorited")
    void testCheckFavorite() throws Exception {
        // Given
        when(favoriteService.isFavorited(100L)).thenReturn(true);

        // When & Then
        mockMvc.perform(get("/api/favorites/check/100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value(100L))
                .andExpect(jsonPath("$.isFavorited").value(true));

        verify(favoriteService).isFavorited(100L);
    }

    @Test
    @DisplayName("GET /api/favorites/check/{listingId} - Should return false when not favorited")
    void testCheckFavoriteFalse() throws Exception {
        // Given
        when(favoriteService.isFavorited(100L)).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/favorites/check/100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value(100L))
                .andExpect(jsonPath("$.isFavorited").value(false));

        verify(favoriteService).isFavorited(100L);
    }
}

