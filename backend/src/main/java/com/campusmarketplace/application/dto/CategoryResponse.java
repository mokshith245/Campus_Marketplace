package com.campusmarketplace.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Category
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String icon;
    private String color;
    private Long parentId;
    private String parentName;
    private List<CategoryResponse> children;
    private Integer displayOrder;
    private Boolean isActive;
    private Long listingsCount; // Will be populated when listings are implemented
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

