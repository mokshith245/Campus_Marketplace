package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CreateListingRequest;
import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.UpdateListingRequest;
import com.campusmarketplace.application.service.FileStorageService;
import com.campusmarketplace.application.service.ListingService;
import com.campusmarketplace.domain.entity.Listing;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/listings")
@RequiredArgsConstructor
@Tag(name = "Listing Management", description = "APIs for managing marketplace listings")
public class ListingController {

    private final ListingService listingService;
    private final FileStorageService fileStorageService;

    @GetMapping
    @Operation(summary = "Get all listings", description = "Get all listings with filters & pagination")
    public ResponseEntity<PageResponse<ListingResponse>> getAllListings(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Listing.ItemCondition condition,
            @RequestParam(required = false) Listing.ListingStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResponse<ListingResponse> listings = listingService.getAllListings(
                categoryId, courseId, minPrice, maxPrice, condition, status,
                search, sortBy, sortDirection, page, size
        );
        return ResponseEntity.ok(listings);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get listing details", description = "Get listing details by ID (increments view count)")
    public ResponseEntity<ListingResponse> getListingById(@PathVariable Long id) {
        ListingResponse listing = listingService.getListingById(id);
        return ResponseEntity.ok(listing);
    }

    @PostMapping
    @Operation(summary = "Create new listing", description = "Create a new listing (Seller only)")
    public ResponseEntity<ListingResponse> createListing(
            @Valid @RequestBody CreateListingRequest request
    ) {
        ListingResponse listing = listingService.createListing(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(listing);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update listing", description = "Update listing details (Owner only)")
    public ResponseEntity<ListingResponse> updateListing(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingRequest request
    ) {
        ListingResponse listing = listingService.updateListing(id, request);
        return ResponseEntity.ok(listing);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete listing", description = "Delete listing (Owner, Admin)")
    public ResponseEntity<Map<String, String>> deleteListing(@PathVariable Long id) {
        listingService.deleteListing(id);
        return ResponseEntity.ok(Map.of("message", "Listing deleted successfully"));
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload listing images", description = "Upload images for a listing (Owner only). Accepts multiple image files.")
    public ResponseEntity<ListingResponse> uploadListingImages(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files
    ) {
        try {
            // Upload images to S3 and get URLs
            List<String> imageUrls = fileStorageService.uploadImages(files, "listings/" + id);
            
            // Update listing with image URLs
            ListingResponse listing = listingService.uploadListingImages(id, imageUrls);
            return ResponseEntity.ok(listing);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload images: " + e.getMessage(), e);
        }
    }

    @PostMapping(value = "/{id}/images/single", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload single listing image", description = "Upload a single image for a listing (Owner only)")
    public ResponseEntity<Map<String, String>> uploadSingleImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            // Upload image to S3
            String imageUrl = fileStorageService.uploadImage(file, "listings/" + id);
            
            // Add to listing
            listingService.uploadListingImages(id, List.of(imageUrl));
            
            return ResponseEntity.ok(Map.of("imageUrl", imageUrl, "message", "Image uploaded successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}/images")
    @Operation(summary = "Delete specific image", description = "Delete a specific image from listing (Owner only)")
    public ResponseEntity<ListingResponse> deleteListingImage(
            @PathVariable Long id,
            @RequestParam String imageUrl
    ) {
        // Delete from S3 first
        fileStorageService.deleteImage(imageUrl);
        
        // Remove from listing
        ListingResponse listing = listingService.deleteListingImage(id, imageUrl);
        return ResponseEntity.ok(listing);
    }

    @PutMapping("/{id}/images/primary")
    @Operation(summary = "Set primary image", description = "Set primary image for listing (Owner only)")
    public ResponseEntity<ListingResponse> setPrimaryImage(
            @PathVariable Long id,
            @RequestParam String imageUrl
    ) {
        ListingResponse listing = listingService.setPrimaryImage(id, imageUrl);
        return ResponseEntity.ok(listing);
    }

    @PostMapping("/{id}/sold")
    @Operation(summary = "Mark listing as sold", description = "Mark listing as sold (Owner only)")
    public ResponseEntity<ListingResponse> markAsSold(@PathVariable Long id) {
        ListingResponse listing = listingService.markAsSold(id);
        return ResponseEntity.ok(listing);
    }

    @PostMapping("/{id}/reactivate")
    @Operation(summary = "Reactivate listing", description = "Reactivate sold/expired listing (Owner only)")
    public ResponseEntity<ListingResponse> reactivateListing(@PathVariable Long id) {
        ListingResponse listing = listingService.reactivateListing(id);
        return ResponseEntity.ok(listing);
    }

    @GetMapping("/my-listings")
    @Operation(summary = "Get my listings", description = "Get current user's listings")
    public ResponseEntity<PageResponse<ListingResponse>> getMyListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResponse<ListingResponse> listings = listingService.getMyListings(page, size);
        return ResponseEntity.ok(listings);
    }

    // Admin endpoints for listing approval

    @GetMapping("/admin/pending")
    @Operation(summary = "Get pending listings", description = "Get all listings pending approval (Admin only)")
    public ResponseEntity<PageResponse<ListingResponse>> getPendingListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResponse<ListingResponse> listings = listingService.getPendingListings(page, size);
        return ResponseEntity.ok(listings);
    }

    @PostMapping("/admin/{id}/approve")
    @Operation(summary = "Approve listing", description = "Approve a pending listing (Admin only)")
    public ResponseEntity<ListingResponse> approveListing(@PathVariable Long id) {
        ListingResponse listing = listingService.approveListing(id);
        return ResponseEntity.ok(listing);
    }

    @PostMapping("/admin/{id}/reject")
    @Operation(summary = "Reject listing", description = "Reject a pending listing (Admin only)")
    public ResponseEntity<ListingResponse> rejectListing(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> request
    ) {
        String rejectionReason = request != null ? request.get("rejectionReason") : null;
        ListingResponse listing = listingService.rejectListing(id, rejectionReason);
        return ResponseEntity.ok(listing);
    }
}

