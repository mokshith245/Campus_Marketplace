package com.campusmarketplace.application.mapper;

import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.domain.entity.Listing;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ListingMapper {

    /**
     * Convert Listing entity to ListingResponse DTO
     */
    public ListingResponse toListingResponse(Listing listing) {
        if (listing == null) {
            return null;
        }

        ListingResponse.ListingResponseBuilder builder = ListingResponse.builder()
                .id(listing.getId())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .price(listing.getPrice())
                .condition(listing.getCondition())
                .status(listing.getStatus())
                .images(listing.getImages())
                .primaryImage(listing.getPrimaryImage())
                .tags(listing.getTags())
                .location(listing.getLocation())
                .viewsCount(listing.getViewsCount())
                .favoritesCount(listing.getFavoritesCount())
                .isNegotiable(listing.getIsNegotiable())
                .isFeatured(listing.getIsFeatured())
                .expiresAt(listing.getExpiresAt())
                .soldAt(listing.getSoldAt())
                .createdAt(listing.getCreatedAt())
                .updatedAt(listing.getUpdatedAt());

        // Set seller information
        if (listing.getSeller() != null) {
            builder.sellerId(listing.getSeller().getId())
                   .sellerName(listing.getSeller().getFullName())
                   .sellerEmail(listing.getSeller().getEmail());
        }

        // Set category information
        if (listing.getCategory() != null) {
            builder.categoryId(listing.getCategory().getId())
                   .categoryName(listing.getCategory().getName());
        }

        // Set course information
        if (listing.getCourse() != null) {
            builder.courseId(listing.getCourse().getId())
                   .courseCode(listing.getCourse().getCourseCode())
                   .courseName(listing.getCourse().getCourseName());
        }

        return builder.build();
    }

    /**
     * Convert list of listings to list of responses
     */
    public List<ListingResponse> toListingResponseList(List<Listing> listings) {
        if (listings == null) {
            return List.of();
        }
        return listings.stream()
                .map(this::toListingResponse)
                .collect(Collectors.toList());
    }
}

