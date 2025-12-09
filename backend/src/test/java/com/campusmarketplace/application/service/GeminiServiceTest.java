package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.SearchCriteria;
import com.campusmarketplace.domain.entity.Course;
import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GeminiService Unit Tests")
class GeminiServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CourseRepository courseRepository;

    @Spy
    private ObjectMapper objectMapper;

    @InjectMocks
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(geminiService, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(geminiService, "model", "gemini-1.5-flash-latest");
        ReflectionTestUtils.setField(geminiService, "maxTokens", 1000);
    }

    @Test
    @DisplayName("Should use fallback parsing when API key is not configured")
    void testFallbackParsingNoApiKey() {
        // Given
        ReflectionTestUtils.setField(geminiService, "apiKey", "");
        String query = "calculus textbook";

        // When
        SearchCriteria result = geminiService.parseSearchQuery(query);

        // Then
        assertNotNull(result);
        assertEquals(query, result.getQuery());
        assertNotNull(result.getKeywords());
    }

    @Test
    @DisplayName("Should extract course code in fallback parsing")
    void testFallbackParsingExtractCourseCode() {
        // Given
        ReflectionTestUtils.setField(geminiService, "apiKey", "");
        String query = "textbook for CMPE202";
        Course mockCourse = Course.builder().id(1L).courseCode("CMPE202").build();
        
        when(courseRepository.findByCourseCode("CMPE202")).thenReturn(Optional.of(mockCourse));

        // When
        SearchCriteria result = geminiService.parseSearchQuery(query);

        // Then
        assertNotNull(result);
        assertEquals("CMPE202", result.getCourseCode());
        assertEquals(1L, result.getCourseId());
    }

    @Test
    @DisplayName("Should extract condition in fallback parsing")
    void testFallbackParsingExtractCondition() {
        // Given
        ReflectionTestUtils.setField(geminiService, "apiKey", "");
        String query = "brand new calculator";

        // When
        SearchCriteria result = geminiService.parseSearchQuery(query);

        // Then
        assertNotNull(result);
        assertEquals(Listing.ItemCondition.NEW, result.getCondition());
    }

    @Test
    @DisplayName("Should extract max price in fallback parsing")
    void testFallbackParsingExtractMaxPrice() {
        // Given
        ReflectionTestUtils.setField(geminiService, "apiKey", "");
        String query = "laptop under $500";

        // When
        SearchCriteria result = geminiService.parseSearchQuery(query);

        // Then
        assertNotNull(result);
        assertEquals("500", result.getMaxPrice().toString());
        assertEquals("price", result.getSortBy());
    }

    @Test
    @DisplayName("Should check if Gemini is configured")
    void testIsConfigured() {
        // Given - API key is set in setUp
        
        // When
        boolean isConfigured = geminiService.isConfigured();

        // Then
        assertTrue(isConfigured);
    }

    @Test
    @DisplayName("Should return false when not configured")
    void testIsNotConfigured() {
        // Given
        ReflectionTestUtils.setField(geminiService, "apiKey", "");

        // When
        boolean isConfigured = geminiService.isConfigured();

        // Then
        assertFalse(isConfigured);
    }
}
