package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Listing;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for advanced search
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest {
    private String query;
    private Long categoryId;
    private Long courseId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Listing.ItemCondition condition;
    private String sortBy; // relevance, price, date
    private int page;
    private int size;
}

