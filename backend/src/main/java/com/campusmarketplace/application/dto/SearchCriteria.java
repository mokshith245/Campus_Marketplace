package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Listing;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Parsed search criteria from natural language query
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchCriteria implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String query;              // Main search keywords
    private Long categoryId;          // Extracted category
    private String categoryName;       // Category name if found
    private Long courseId;             // Extracted course
    private String courseCode;         // Course code if found
    private Listing.ItemCondition condition;  // Item condition
    private BigDecimal minPrice;       // Minimum price if mentioned
    private BigDecimal maxPrice;       // Maximum price if mentioned
    private List<String> keywords;     // Extracted keywords
    private String sortBy;             // Suggested sort order
    private String intent;             // User intent (e.g., "find_textbook", "buy_cheap_item")
}

