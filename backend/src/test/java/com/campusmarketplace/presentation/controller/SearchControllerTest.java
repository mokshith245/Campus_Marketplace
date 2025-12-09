package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.service.SearchService;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SearchController.class)
@DisplayName("SearchController Unit Tests")
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SearchService searchService;

    private ListingResponse listingResponse;
    private PageResponse<ListingResponse> pageResponse;

    @BeforeEach
    void setUp() {
        listingResponse = ListingResponse.builder()
                .id(1L)
                .title("Calculus Textbook")
                .description("Calculus I textbook")
                .price(new BigDecimal("50.00"))
                .condition(Listing.ItemCondition.GOOD)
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
    @DisplayName("GET /api/search - Should perform advanced search")
    void testSearch() throws Exception {
        // Given
        when(searchService.search(any())).thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/api/search")
                        .param("query", "calculus")
                        .param("categoryId", "1")
                        .param("minPrice", "10")
                        .param("maxPrice", "100")
                        .param("sortBy", "relevance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].title").value("Calculus Textbook"));

        verify(searchService).search(any());
    }

    @Test
    @DisplayName("GET /api/search/suggestions - Should return suggestions")
    void testGetSuggestions() throws Exception {
        // Given
        List<String> suggestions = Arrays.asList("calculus textbook", "calculus book", "calculus course");
        when(searchService.getSuggestions("calc")).thenReturn(suggestions);

        // When & Then
        mockMvc.perform(get("/api/search/suggestions")
                        .param("query", "calc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions").isArray())
                .andExpect(jsonPath("$.suggestions[0]").value("calculus textbook"))
                .andExpect(jsonPath("$.query").value("calc"));

        verify(searchService).getSuggestions("calc");
    }

    @Test
    @DisplayName("POST /api/search/smart - Should perform smart search")
    void testSmartSearch() throws Exception {
        // Given
        Map<String, String> request = Map.of("query", "cheap calculus textbook in good condition");
        when(searchService.smartSearch("cheap calculus textbook in good condition")).thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(post("/api/search/smart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L));

        verify(searchService).smartSearch("cheap calculus textbook in good condition");
    }

    @Test
    @DisplayName("GET /api/search/filters - Should return filter options")
    void testGetFilterOptions() throws Exception {
        // Given
        Map<String, Object> filters = Map.of(
                "categories", Arrays.asList(Map.of("id", 1L, "name", "Textbooks")),
                "courses", Arrays.asList(Map.of("id", 1L, "code", "MATH131")),
                "conditions", Arrays.asList("NEW", "LIKE_NEW", "GOOD"),
                "priceRanges", Map.of("min", BigDecimal.ZERO, "max", new BigDecimal("10000"))
        );
        when(searchService.getFilterOptions()).thenReturn(filters);

        // When & Then
        mockMvc.perform(get("/api/search/filters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories").isArray())
                .andExpect(jsonPath("$.courses").isArray())
                .andExpect(jsonPath("$.conditions").isArray())
                .andExpect(jsonPath("$.priceRanges").exists());

        verify(searchService).getFilterOptions();
    }
}

