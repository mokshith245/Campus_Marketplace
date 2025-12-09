package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Listing;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Listing
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingResponse {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private Listing.ItemCondition condition;
    private Listing.ListingStatus status;
    private List<String> images;
    private String primaryImage;
    private List<String> tags;
    private String location;
    private Integer viewsCount;
    private Integer favoritesCount;
    private Boolean isNegotiable;
    private Boolean isFeatured;
    private LocalDateTime expiresAt;
    private LocalDateTime soldAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Related entities
    private Long sellerId;
    private String sellerName;
    private String sellerEmail;
    private Long categoryId;
    private String categoryName;
    private Long courseId;
    private String courseCode;
    private String courseName;
}

