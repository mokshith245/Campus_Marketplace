package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CategoryResponse;
import com.campusmarketplace.application.dto.CreateCategoryRequest;
import com.campusmarketplace.application.dto.UpdateCategoryRequest;
import com.campusmarketplace.application.mapper.CategoryMapper;
import com.campusmarketplace.domain.entity.Category;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.domain.repository.ListingRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ListingRepository listingRepository;
    private final CategoryMapper categoryMapper;
    private final SecurityContextHelper securityContextHelper;

    /**
     * Get all active categories
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAllActive();
        return categoryMapper.toCategoryResponseList(categories);
    }

    /**
     * Get category by ID
     */
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        return categoryMapper.toCategoryResponse(category);
    }

    /**
     * Create new category (Admin only)
     */
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        securityContextHelper.requireAdmin();

        // Check if slug already exists
        if (categoryRepository.existsBySlug(request.getSlug())) {
            throw new RuntimeException("Category with slug '" + request.getSlug() + "' already exists");
        }

        Category.CategoryBuilder builder = Category.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .icon(request.getIcon())
                .color(request.getColor())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .isActive(true);

        // Set parent if provided
        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent category not found with id: " + request.getParentId()));
            
            // Prevent circular reference: check if parent is not a child of this category
            if (!parent.getIsActive()) {
                throw new RuntimeException("Cannot set inactive category as parent");
            }
            
            builder.parent(parent);
        }

        Category category = categoryRepository.save(builder.build());
        log.info("Category created: {} (ID: {})", category.getName(), category.getId());

        return categoryMapper.toCategoryResponse(category);
    }

    /**
     * Update category (Admin only)
     */
    @Transactional
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        securityContextHelper.requireAdmin();

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        // Update fields if provided
        if (request.getName() != null) {
            category.setName(request.getName());
        }
        if (request.getSlug() != null && !request.getSlug().equals(category.getSlug())) {
            // Check if new slug already exists
            if (categoryRepository.existsBySlug(request.getSlug())) {
                throw new RuntimeException("Category with slug '" + request.getSlug() + "' already exists");
            }
            category.setSlug(request.getSlug());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getColor() != null) {
            category.setColor(request.getColor());
        }
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
            
            // If deactivating, also deactivate children
            if (!request.getIsActive() && category.getChildren() != null) {
                category.getChildren().forEach(child -> child.setIsActive(false));
            }
        }

        // Update parent if provided
        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new RuntimeException("Category cannot be its own parent");
            }
            
            Category newParent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent category not found with id: " + request.getParentId()));
            
            // Prevent circular reference
            if (isDescendant(newParent, id)) {
                throw new RuntimeException("Cannot set category as parent: would create circular reference");
            }
            
            category.setParent(newParent);
        } else if (request.getParentId() == null && category.getParent() != null) {
            // Remove parent (make it a root category)
            category.setParent(null);
        }

        category = categoryRepository.save(category);
        log.info("Category updated: {} (ID: {})", category.getName(), category.getId());

        return categoryMapper.toCategoryResponse(category);
    }

    /**
     * Soft delete category (Admin only)
     */
    @Transactional
    public void deleteCategory(Long id) {
        securityContextHelper.requireAdmin();

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        // Soft delete by setting isActive to false
        category.setIsActive(false);
        
        // Also soft delete children
        if (category.getChildren() != null) {
            category.getChildren().forEach(child -> child.setIsActive(false));
        }

        categoryRepository.save(category);
        log.info("Category soft deleted: {} (ID: {})", category.getName(), category.getId());
    }

    /**
     * Get child categories (subcategories) of a category
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubcategories(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        List<Category> children = categoryRepository.findChildrenByParentId(id);
        return categoryMapper.toCategoryResponseList(children);
    }

    /**
     * Get listings in category
     */
    @Transactional(readOnly = true)
    public List<Object> getListingsInCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        // Return count for now - full listing details can be retrieved via /api/listings?categoryId={id}
        long count = listingRepository.countByCategoryIdAndStatus(id, com.campusmarketplace.domain.entity.Listing.ListingStatus.AVAILABLE);
        log.info("Found {} active listings in category: {} (ID: {})", count, category.getName(), category.getId());
        
        return List.of(Map.of("categoryId", id, "count", count, "message", "Use /api/listings?categoryId=" + id + " to get listing details"));
    }

    /**
     * Helper method to check if a category is a descendant of another
     * Used to prevent circular references
     */
    private boolean isDescendant(Category category, Long ancestorId) {
        if (category == null) {
            return false;
        }
        if (category.getId().equals(ancestorId)) {
            return true;
        }
        return isDescendant(category.getParent(), ancestorId);
    }
}

