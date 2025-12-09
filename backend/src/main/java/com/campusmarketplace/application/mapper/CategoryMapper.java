package com.campusmarketplace.application.mapper;

import com.campusmarketplace.application.dto.CategoryResponse;
import com.campusmarketplace.domain.entity.Category;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CategoryMapper {

    /**
     * Convert Category entity to CategoryResponse DTO
     * Includes children recursively if present
     */
    public CategoryResponse toCategoryResponse(Category category) {
        if (category == null) {
            return null;
        }

        CategoryResponse.CategoryResponseBuilder builder = CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .icon(category.getIcon())
                .color(category.getColor())
                .displayOrder(category.getDisplayOrder())
                .isActive(category.getIsActive())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .listingsCount(0L); // Will be populated when listings are implemented

        // Set parent information if exists
        if (category.getParent() != null) {
            builder.parentId(category.getParent().getId())
                   .parentName(category.getParent().getName());
        }

        // Map children recursively if present
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            List<CategoryResponse> children = category.getChildren().stream()
                    .filter(child -> child.getIsActive()) // Only include active children
                    .map(this::toCategoryResponse)
                    .collect(Collectors.toList());
            builder.children(children);
        }

        return builder.build();
    }

    /**
     * Convert Category entity to CategoryResponse DTO without children
     * Useful for performance when children are not needed
     */
    public CategoryResponse toCategoryResponseWithoutChildren(Category category) {
        if (category == null) {
            return null;
        }

        CategoryResponse.CategoryResponseBuilder builder = CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .icon(category.getIcon())
                .color(category.getColor())
                .displayOrder(category.getDisplayOrder())
                .isActive(category.getIsActive())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .listingsCount(0L);

        if (category.getParent() != null) {
            builder.parentId(category.getParent().getId())
                   .parentName(category.getParent().getName());
        }

        return builder.build();
    }

    /**
     * Convert list of categories to list of responses
     */
    public List<CategoryResponse> toCategoryResponseList(List<Category> categories) {
        if (categories == null) {
            return List.of();
        }
        return categories.stream()
                .map(this::toCategoryResponseWithoutChildren)
                .collect(Collectors.toList());
    }
}

