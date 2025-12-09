package com.campusmarketplace.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Favorite
 * Note: Listing details will be included when listings are implemented
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteResponse {
    private Long id;
    private Long userId;
    private Long listingId; // product_id in database
    private LocalDateTime createdAt;
    // TODO: Add listing details when listings are implemented
    // private ListingResponse listing;
}

