package com.campusmarketplace.application.dto;

import com.campusmarketplace.domain.entity.Listing;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Request DTO for creating a new listing
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateListingRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 5000, message = "Description must be between 10 and 5000 characters")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    private BigDecimal price;

    @NotNull(message = "Condition is required")
    private Listing.ItemCondition condition;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private Long courseId; // Optional: for textbook listings

    private List<String> tags;

    private String location;

    @Builder.Default
    private Boolean isNegotiable = true;

    private LocalDateTime expiresAt; // Optional: auto-expire date
}

