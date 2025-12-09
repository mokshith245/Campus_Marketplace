package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.FavoriteResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
@Tag(name = "Favorites", description = "APIs for managing user favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    @Operation(summary = "Get user's favorited listings", description = "Get all favorited listings for the current user (paginated)")
    public ResponseEntity<PageResponse<FavoriteResponse>> getUserFavorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResponse<FavoriteResponse> favorites = favoriteService.getUserFavorites(page, size);
        return ResponseEntity.ok(favorites);
    }

    @PostMapping("/{listingId}")
    @Operation(summary = "Add listing to favorites", description = "Add a listing to the current user's favorites")
    public ResponseEntity<FavoriteResponse> addFavorite(@PathVariable Long listingId) {
        FavoriteResponse favorite = favoriteService.addFavorite(listingId);
        return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
    }

    @DeleteMapping("/{listingId}")
    @Operation(summary = "Remove from favorites", description = "Remove a listing from the current user's favorites")
    public ResponseEntity<Map<String, String>> removeFavorite(@PathVariable Long listingId) {
        favoriteService.removeFavorite(listingId);
        return ResponseEntity.ok(Map.of("message", "Favorite removed successfully"));
    }

    @GetMapping("/check/{listingId}")
    @Operation(summary = "Check if listing is favorited", description = "Check if a listing is in the current user's favorites")
    public ResponseEntity<Map<String, Object>> checkFavorite(@PathVariable Long listingId) {
        boolean isFavorited = favoriteService.isFavorited(listingId);
        return ResponseEntity.ok(Map.of(
            "listingId", listingId,
            "isFavorited", isFavorited
        ));
    }
}

