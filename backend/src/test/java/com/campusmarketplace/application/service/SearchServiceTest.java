package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.SearchRequest;
import com.campusmarketplace.application.mapper.ListingMapper;
import com.campusmarketplace.domain.entity.Category;
import com.campusmarketplace.domain.entity.Course;
import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.entity.Listing.ListingStatus;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.campusmarketplace.domain.repository.ListingRepository;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SearchService Unit Tests")
class SearchServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ListingMapper listingMapper;

    @Mock
    private GeminiService geminiService;

    @InjectMocks
    private SearchService searchService;

    private Listing testListing;
    private ListingResponse listingResponse;
    private SearchRequest searchRequest;

    @BeforeEach
    void setUp() {
        testListing = Listing.builder()
                .id(1L)
                .title("Calculus Textbook")
                .description("Calculus I textbook in good condition")
                .price(new BigDecimal("50.00"))
                .condition(Listing.ItemCondition.GOOD)
                .status(ListingStatus.AVAILABLE)
                .build();

        listingResponse = ListingResponse.builder()
                .id(1L)
                .title("Calculus Textbook")
                .price(new BigDecimal("50.00"))
                .build();

        searchRequest = SearchRequest.builder()
                .query("calculus")
                .categoryId(1L)
                .minPrice(new BigDecimal("10.00"))
                .maxPrice(new BigDecimal("100.00"))
                .page(0)
                .size(20)
                .sortBy("relevance")
                .build();
    }

    @Test
    @DisplayName("Should perform full-text search")
    void testSearchWithQuery() {
        // Given
        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        when(listingRepository.searchByText("calculus", any(Pageable.class))).thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        PageResponse<ListingResponse> result = searchService.search(searchRequest);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(listingRepository).searchByText("calculus", any(Pageable.class));
    }

    @Test
    @DisplayName("Should perform filtered search without query")
    void testSearchWithoutQuery() {
        // Given
        SearchRequest request = SearchRequest.builder()
                .categoryId(1L)
                .minPrice(new BigDecimal("10.00"))
                .maxPrice(new BigDecimal("100.00"))
                .page(0)
                .size(20)
                .build();

        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        when(listingRepository.searchWithFilters(any(), any(), any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        PageResponse<ListingResponse> result = searchService.search(request);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(listingRepository).searchWithFilters(any(), any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Should get search suggestions")
    void testGetSuggestions() {
        // Given
        String query = "calc";

        // When
        List<String> suggestions = searchService.getSuggestions(query);

        // Then
        assertNotNull(suggestions);
        assertFalse(suggestions.isEmpty());
    }

    @Test
    @DisplayName("Should return empty suggestions for short query")
    void testGetSuggestionsShortQuery() {
        // Given
        String query = "a";

        // When
        List<String> suggestions = searchService.getSuggestions(query);

        // Then
        assertTrue(suggestions.isEmpty());
    }

    @Test
    @DisplayName("Should perform smart search with Gemini parsing")
    void testSmartSearch() {
        // Given
        String naturalQuery = "cheap calculus textbook in good condition";
        
        com.campusmarketplace.application.dto.SearchCriteria criteria = 
                com.campusmarketplace.application.dto.SearchCriteria.builder()
                        .query("calculus textbook")
                        .condition(Listing.ItemCondition.GOOD)
                        .maxPrice(new BigDecimal("50"))
                        .keywords(Arrays.asList("calculus", "textbook"))
                        .sortBy("price")
                        .build();

        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        
        when(geminiService.parseSearchQuery(naturalQuery)).thenReturn(criteria);
        when(listingRepository.searchWithFilters(any(), any(), any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        PageResponse<ListingResponse> result = searchService.smartSearch(naturalQuery);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(geminiService).parseSearchQuery(naturalQuery);
        verify(listingRepository).searchWithFilters(any(), any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Should fallback to basic search on Gemini error")
    void testSmartSearchFallback() {
        // Given
        String naturalQuery = "calculus textbook";
        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        
        when(geminiService.parseSearchQuery(naturalQuery)).thenThrow(new RuntimeException("API error"));
        when(listingRepository.searchByText(anyString(), any(Pageable.class))).thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        PageResponse<ListingResponse> result = searchService.smartSearch(naturalQuery);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(geminiService).parseSearchQuery(naturalQuery);
        verify(listingRepository).searchByText(anyString(), any(Pageable.class));
    }

    @Test
    @DisplayName("Should return empty result for empty query")
    void testSmartSearchEmptyQuery() {
        // When
        PageResponse<ListingResponse> result = searchService.smartSearch("");

        // Then
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        assertEquals(0L, result.getTotalElements());
        verify(geminiService, never()).parseSearchQuery(anyString());
    }

    @Test
    @DisplayName("Should get filter options")
    void testGetFilterOptions() {
        // Given
        Category category = Category.builder()
                .id(1L)
                .name("Textbooks")
                .slug("textbooks")
                .isActive(true)
                .build();

        Course course = Course.builder()
                .id(1L)
                .courseCode("MATH131")
                .courseName("Calculus I")
                .isActive(true)
                .build();

        when(categoryRepository.findAllActive()).thenReturn(Arrays.asList(category));
        when(courseRepository.findAllActive()).thenReturn(Arrays.asList(course));

        // When
        Map<String, Object> filters = searchService.getFilterOptions();

        // Then
        assertNotNull(filters);
        assertTrue(filters.containsKey("categories"));
        assertTrue(filters.containsKey("courses"));
        assertTrue(filters.containsKey("conditions"));
        assertTrue(filters.containsKey("priceRanges"));
        verify(categoryRepository).findAllActive();
        verify(courseRepository).findAllActive();
    }

    @Test
    @DisplayName("Should sort by price when requested")
    void testSearchSortByPrice() {
        // Given
        SearchRequest request = SearchRequest.builder()
                .query("textbook")
                .sortBy("price")
                .page(0)
                .size(20)
                .build();

        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        when(listingRepository.searchByText(anyString(), any(Pageable.class))).thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        searchService.search(request);

        // Then
        verify(listingRepository).searchByText(anyString(), any(Pageable.class));
    }

    @Test
    @DisplayName("Should sort by date when requested")
    void testSearchSortByDate() {
        // Given
        SearchRequest request = SearchRequest.builder()
                .query("textbook")
                .sortBy("date")
                .page(0)
                .size(20)
                .build();

        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        when(listingRepository.searchByText(anyString(), any(Pageable.class))).thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        searchService.search(request);

        // Then
        verify(listingRepository).searchByText(anyString(), any(Pageable.class));
    }
}

