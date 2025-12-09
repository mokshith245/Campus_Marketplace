package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.FavoriteResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.mapper.FavoriteMapper;
import com.campusmarketplace.domain.entity.Favorite;
import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.repository.FavoriteRepository;
import com.campusmarketplace.domain.repository.ListingRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ListingRepository listingRepository;
    private final FavoriteMapper favoriteMapper;
    private final SecurityContextHelper securityContextHelper;

    /**
     * Get user's favorited listings (paginated)
     */
    @Transactional(readOnly = true)
    public PageResponse<FavoriteResponse> getUserFavorites(int page, int size) {
        User currentUser = securityContextHelper.getCurrentUser();
        Long userId = currentUser.getId();

        Pageable pageable = PageRequest.of(page, size);
        Page<Favorite> favoritePage = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        List<FavoriteResponse> favorites = favoritePage.getContent().stream()
                .map(favoriteMapper::toFavoriteResponse)
                .collect(Collectors.toList());

        return PageResponse.<FavoriteResponse>builder()
                .content(favorites)
                .pageNumber(favoritePage.getNumber())
                .pageSize(favoritePage.getSize())
                .totalElements(favoritePage.getTotalElements())
                .totalPages(favoritePage.getTotalPages())
                .last(favoritePage.isLast())
                .first(favoritePage.isFirst())
                .build();
    }

    /**
     * Add listing to favorites
     */
    @Transactional
    public FavoriteResponse addFavorite(Long listingId) {
        User currentUser = securityContextHelper.getCurrentUser();
        Long userId = currentUser.getId();

        // Check if already favorited
        if (favoriteRepository.existsByUserIdAndProductId(userId, listingId)) {
            throw new RuntimeException("Listing is already in favorites");
        }

        // Validate that listing exists
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + listingId));

        if (listing.getStatus() != Listing.ListingStatus.AVAILABLE) {
            throw new RuntimeException("Cannot favorite a listing that is not available");
        }

        Favorite favorite = Favorite.builder()
                .user(currentUser)
                .productId(listingId)
                .build();

        favorite = favoriteRepository.save(favorite);
        log.info("Listing {} added to favorites for user {} (ID: {})", listingId, userId, favorite.getId());

        // Update favorite_count on listing
        listing.incrementFavorites();
        listingRepository.save(listing);

        return favoriteMapper.toFavoriteResponse(favorite);
    }

    /**
     * Remove listing from favorites
     */
    @Transactional
    public void removeFavorite(Long listingId) {
        User currentUser = securityContextHelper.getCurrentUser();
        Long userId = currentUser.getId();

        Favorite favorite = favoriteRepository.findByUserIdAndProductId(userId, listingId)
                .orElseThrow(() -> new RuntimeException("Favorite not found"));

        favoriteRepository.delete(favorite);
        log.info("Listing {} removed from favorites for user {}", listingId, userId);

        // Update favorite_count on listing
        listingRepository.findById(listingId).ifPresent(listing -> {
            listing.decrementFavorites();
            listingRepository.save(listing);
        });
    }

    /**
     * Check if listing is favorited by current user
     */
    @Transactional(readOnly = true)
    public boolean isFavorited(Long listingId) {
        User currentUser = securityContextHelper.getCurrentUser();
        Long userId = currentUser.getId();

        return favoriteRepository.existsByUserIdAndProductId(userId, listingId);
    }
}

