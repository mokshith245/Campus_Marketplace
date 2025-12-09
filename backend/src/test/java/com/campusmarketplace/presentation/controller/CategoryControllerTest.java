package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CategoryResponse;
import com.campusmarketplace.application.dto.CreateCategoryRequest;
import com.campusmarketplace.application.dto.UpdateCategoryRequest;
import com.campusmarketplace.application.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@DisplayName("CategoryController Unit Tests")
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoryService categoryService;

    private CategoryResponse testCategoryResponse;
    private CreateCategoryRequest createRequest;
    private UpdateCategoryRequest updateRequest;

    @BeforeEach
    void setUp() {
        testCategoryResponse = CategoryResponse.builder()
                .id(1L)
                .name("Electronics")
                .slug("electronics")
                .description("Electronic items")
                .isActive(true)
                .displayOrder(1)
                .listingsCount(0L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createRequest = CreateCategoryRequest.builder()
                .name("Electronics")
                .slug("electronics")
                .description("Electronic items")
                .displayOrder(1)
                .build();

        updateRequest = UpdateCategoryRequest.builder()
                .name("Updated Electronics")
                .description("Updated description")
                .build();
    }

    @Test
    @DisplayName("GET /api/categories - Should return all categories")
    void testGetAllCategories() throws Exception {
        // Given
        List<CategoryResponse> categories = Arrays.asList(testCategoryResponse);
        when(categoryService.getAllCategories()).thenReturn(categories);

        // When & Then
        mockMvc.perform(get("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Electronics"))
                .andExpect(jsonPath("$[0].slug").value("electronics"));

        verify(categoryService).getAllCategories();
    }

    @Test
    @DisplayName("GET /api/categories/{id} - Should return category by ID")
    void testGetCategoryById() throws Exception {
        // Given
        when(categoryService.getCategoryById(1L)).thenReturn(testCategoryResponse);

        // When & Then
        mockMvc.perform(get("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.slug").value("electronics"));

        verify(categoryService).getCategoryById(1L);
    }

    @Test
    @DisplayName("POST /api/categories - Should create category")
    void testCreateCategory() throws Exception {
        // Given
        when(categoryService.createCategory(any(CreateCategoryRequest.class)))
                .thenReturn(testCategoryResponse);

        // When & Then
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Electronics"));

        verify(categoryService).createCategory(any(CreateCategoryRequest.class));
    }

    @Test
    @DisplayName("POST /api/categories - Should return 400 for invalid request")
    void testCreateCategoryInvalidRequest() throws Exception {
        // Given
        CreateCategoryRequest invalidRequest = CreateCategoryRequest.builder()
                .name("") // Empty name should fail validation
                .slug("")
                .build();

        // When & Then
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).createCategory(any());
    }

    @Test
    @DisplayName("PUT /api/categories/{id} - Should update category")
    void testUpdateCategory() throws Exception {
        // Given
        CategoryResponse updatedResponse = CategoryResponse.builder()
                .id(1L)
                .name("Updated Electronics")
                .slug("electronics")
                .build();

        when(categoryService.updateCategory(anyLong(), any(UpdateCategoryRequest.class)))
                .thenReturn(updatedResponse);

        // When & Then
        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Electronics"));

        verify(categoryService).updateCategory(eq(1L), any(UpdateCategoryRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/categories/{id} - Should delete category")
    void testDeleteCategory() throws Exception {
        // Given
        doNothing().when(categoryService).deleteCategory(1L);

        // When & Then
        mockMvc.perform(delete("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Category deleted successfully"));

        verify(categoryService).deleteCategory(1L);
    }

    @Test
    @DisplayName("GET /api/categories/{id}/subcategories - Should return subcategories")
    void testGetSubcategories() throws Exception {
        // Given
        List<CategoryResponse> subcategories = Arrays.asList(testCategoryResponse);
        when(categoryService.getSubcategories(1L)).thenReturn(subcategories);

        // When & Then
        mockMvc.perform(get("/api/categories/1/subcategories")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L));

        verify(categoryService).getSubcategories(1L);
    }

    @Test
    @DisplayName("GET /api/categories/{id}/listings - Should return listings")
    void testGetListingsInCategory() throws Exception {
        // Given
        when(categoryService.getListingsInCategory(1L)).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/categories/1/listings")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(1L))
                .andExpect(jsonPath("$.listings").isArray())
                .andExpect(jsonPath("$.message").value("Listings feature not yet implemented"));

        verify(categoryService).getListingsInCategory(1L);
    }
}

