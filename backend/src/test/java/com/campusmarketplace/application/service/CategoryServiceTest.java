package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CategoryResponse;
import com.campusmarketplace.application.dto.CreateCategoryRequest;
import com.campusmarketplace.application.dto.UpdateCategoryRequest;
import com.campusmarketplace.application.mapper.CategoryMapper;
import com.campusmarketplace.domain.entity.Category;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryService Unit Tests")
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private CategoryService categoryService;

    private Category testCategory;
    private Category testParentCategory;
    private CategoryResponse testCategoryResponse;
    private User adminUser;

    @BeforeEach
    void setUp() {
        // Setup test data
        testParentCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .slug("electronics")
                .description("Electronic items")
                .isActive(true)
                .displayOrder(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testCategory = Category.builder()
                .id(2L)
                .name("Laptops")
                .slug("laptops")
                .description("Laptop computers")
                .parent(testParentCategory)
                .isActive(true)
                .displayOrder(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testCategoryResponse = CategoryResponse.builder()
                .id(2L)
                .name("Laptops")
                .slug("laptops")
                .description("Laptop computers")
                .parentId(1L)
                .parentName("Electronics")
                .isActive(true)
                .displayOrder(1)
                .listingsCount(0L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        adminUser = User.builder()
                .id(1L)
                .email("admin@test.edu")
                .role(UserRole.ADMIN)
                .build();
    }

    @Test
    @DisplayName("Should get all active categories")
    void testGetAllCategories() {
        // Given
        List<Category> categories = Arrays.asList(testCategory);
        List<CategoryResponse> expectedResponses = Arrays.asList(testCategoryResponse);

        when(categoryRepository.findAllActive()).thenReturn(categories);
        when(categoryMapper.toCategoryResponseList(categories)).thenReturn(expectedResponses);

        // When
        List<CategoryResponse> result = categoryService.getAllCategories();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Laptops", result.get(0).getName());
        verify(categoryRepository).findAllActive();
        verify(categoryMapper).toCategoryResponseList(categories);
    }

    @Test
    @DisplayName("Should get category by ID")
    void testGetCategoryById() {
        // Given
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(testCategory));
        when(categoryMapper.toCategoryResponse(testCategory)).thenReturn(testCategoryResponse);

        // When
        CategoryResponse result = categoryService.getCategoryById(2L);

        // Then
        assertNotNull(result);
        assertEquals("Laptops", result.getName());
        assertEquals(2L, result.getId());
        verify(categoryRepository).findById(2L);
        verify(categoryMapper).toCategoryResponse(testCategory);
    }

    @Test
    @DisplayName("Should throw exception when category not found")
    void testGetCategoryByIdNotFound() {
        // Given
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoryService.getCategoryById(999L);
        });

        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(categoryRepository).findById(999L);
    }

    @Test
    @DisplayName("Should create category successfully")
    void testCreateCategory() {
        // Given
        CreateCategoryRequest request = CreateCategoryRequest.builder()
                .name("Smartphones")
                .slug("smartphones")
                .description("Mobile phones")
                .parentId(1L)
                .displayOrder(2)
                .build();

        Category savedCategory = Category.builder()
                .id(3L)
                .name("Smartphones")
                .slug("smartphones")
                .description("Mobile phones")
                .parent(testParentCategory)
                .isActive(true)
                .displayOrder(2)
                .build();

        CategoryResponse expectedResponse = CategoryResponse.builder()
                .id(3L)
                .name("Smartphones")
                .slug("smartphones")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(categoryRepository.existsBySlug("smartphones")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testParentCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);
        when(categoryMapper.toCategoryResponse(any(Category.class))).thenReturn(expectedResponse);

        // When
        CategoryResponse result = categoryService.createCategory(request);

        // Then
        assertNotNull(result);
        assertEquals("Smartphones", result.getName());
        verify(securityContextHelper).requireAdmin();
        verify(categoryRepository).existsBySlug("smartphones");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when creating category with duplicate slug")
    void testCreateCategoryDuplicateSlug() {
        // Given
        CreateCategoryRequest request = CreateCategoryRequest.builder()
                .name("Laptops")
                .slug("laptops")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(categoryRepository.existsBySlug("laptops")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoryService.createCategory(request);
        });

        assertEquals("Category with slug 'laptops' already exists", exception.getMessage());
        verify(securityContextHelper).requireAdmin();
        verify(categoryRepository).existsBySlug("laptops");
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Should update category successfully")
    void testUpdateCategory() {
        // Given
        UpdateCategoryRequest request = UpdateCategoryRequest.builder()
                .name("Updated Laptops")
                .description("Updated description")
                .isActive(true)
                .build();

        Category updatedCategory = Category.builder()
                .id(2L)
                .name("Updated Laptops")
                .slug("laptops")
                .description("Updated description")
                .isActive(true)
                .build();

        CategoryResponse expectedResponse = CategoryResponse.builder()
                .id(2L)
                .name("Updated Laptops")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(updatedCategory);
        when(categoryMapper.toCategoryResponse(any(Category.class))).thenReturn(expectedResponse);

        // When
        CategoryResponse result = categoryService.updateCategory(2L, request);

        // Then
        assertNotNull(result);
        assertEquals("Updated Laptops", result.getName());
        verify(securityContextHelper).requireAdmin();
        verify(categoryRepository).findById(2L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent category")
    void testUpdateCategoryNotFound() {
        // Given
        UpdateCategoryRequest request = UpdateCategoryRequest.builder()
                .name("Updated")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoryService.updateCategory(999L, request);
        });

        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(securityContextHelper).requireAdmin();
        verify(categoryRepository).findById(999L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Should soft delete category")
    void testDeleteCategory() {
        // Given
        doNothing().when(securityContextHelper).requireAdmin();
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // When
        categoryService.deleteCategory(2L);

        // Then
        assertFalse(testCategory.getIsActive());
        verify(securityContextHelper).requireAdmin();
        verify(categoryRepository).findById(2L);
        verify(categoryRepository).save(testCategory);
    }

    @Test
    @DisplayName("Should get subcategories")
    void testGetSubcategories() {
        // Given
        List<Category> subcategories = Arrays.asList(testCategory);
        List<CategoryResponse> expectedResponses = Arrays.asList(testCategoryResponse);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testParentCategory));
        when(categoryRepository.findChildrenByParentId(1L)).thenReturn(subcategories);
        when(categoryMapper.toCategoryResponseList(subcategories)).thenReturn(expectedResponses);

        // When
        List<CategoryResponse> result = categoryService.getSubcategories(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).findChildrenByParentId(1L);
    }

    @Test
    @DisplayName("Should get listings in category (placeholder)")
    void testGetListingsInCategory() {
        // Given
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(testCategory));

        // When
        List<Object> result = categoryService.getListingsInCategory(2L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(categoryRepository).findById(2L);
    }

    @Test
    @DisplayName("Should prevent circular reference when updating parent")
    void testUpdateCategoryCircularReference() {
        // Given
        UpdateCategoryRequest request = UpdateCategoryRequest.builder()
                .parentId(2L) // Trying to set itself as parent
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(testCategory));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoryService.updateCategory(2L, request);
        });

        assertEquals("Category cannot be its own parent", exception.getMessage());
        verify(securityContextHelper).requireAdmin();
        verify(categoryRepository).findById(2L);
    }
}

