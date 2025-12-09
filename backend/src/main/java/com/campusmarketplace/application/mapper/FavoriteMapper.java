package com.campusmarketplace.application.mapper;

import com.campusmarketplace.application.dto.FavoriteResponse;
import com.campusmarketplace.domain.entity.Favorite;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FavoriteMapper {

    /**
     * Convert Favorite entity to FavoriteResponse DTO
     */
    public FavoriteResponse toFavoriteResponse(Favorite favorite) {
        if (favorite == null) {
            return null;
        }

        return FavoriteResponse.builder()
                .id(favorite.getId())
                .userId(favorite.getUser() != null ? favorite.getUser().getId() : null)
                .listingId(favorite.getProductId())
                .createdAt(favorite.getCreatedAt())
                .build();
    }

    /**
     * Convert list of favorites to list of responses
     */
    public List<FavoriteResponse> toFavoriteResponseList(List<Favorite> favorites) {
        if (favorites == null) {
            return List.of();
        }
        return favorites.stream()
                .map(this::toFavoriteResponse)
                .collect(Collectors.toList());
    }
}

