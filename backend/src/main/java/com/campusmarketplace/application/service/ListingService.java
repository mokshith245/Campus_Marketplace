package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CreateListingRequest;
import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.UpdateListingRequest;
import com.campusmarketplace.application.mapper.ListingMapper;
import com.campusmarketplace.domain.entity.Category;
import com.campusmarketplace.domain.entity.Course;
import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.entity.Listing.ItemCondition;
import com.campusmarketplace.domain.entity.Listing.ListingStatus;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.campusmarketplace.domain.repository.ListingRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListingService {

    private final ListingRepository listingRepository;
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final ListingMapper listingMapper;
    private final SecurityContextHelper securityContextHelper;

    /**
     * Get all listings with filters & pagination
     */
    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> getAllListings(
            Long categoryId,
            Long courseId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            ItemCondition condition,
            ListingStatus status,
            String search,
            String sortBy,
            String sortDirection,
            int page,
            int size
    ) {
        Sort sort = sortDirection != null && sortDirection.equalsIgnoreCase("desc")
                ? Sort.by(sortBy != null ? sortBy : "createdAt").descending()
                : Sort.by(sortBy != null ? sortBy : "createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Listing> listingPage;

        // For non-admin users, only show AVAILABLE listings
        // Admins can see all statuses if explicitly requested
        ListingStatus filterStatus = status;
        boolean isAdmin = false;
        try {
            isAdmin = securityContextHelper.isAdmin();
        } catch (Exception e) {
            // User not authenticated or error getting admin status - treat as non-admin
            log.debug("Could not determine admin status, treating as non-admin: {}", e.getMessage());
        }
        
        if (filterStatus == null && !isAdmin) {
            filterStatus = ListingStatus.AVAILABLE;
        }

        // Use advanced search if any filters are provided
        if (categoryId != null || courseId != null || minPrice != null || maxPrice != null
                || condition != null || filterStatus != null || (search != null && !search.trim().isEmpty())) {
            // For native queries, ignore Pageable sort to avoid camelCase/snake_case mismatch
            listingPage = listingRepository.searchWithFilters(
                    categoryId, courseId, minPrice, maxPrice, 
                    condition != null ? condition.name() : null,
                    filterStatus != null ? filterStatus.name() : ListingStatus.AVAILABLE.name(), 
                    search, 
                    PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted())
            );
        } else {
            // Default: show only active listings
            listingPage = listingRepository.findActiveListings(pageable);
        }

        List<ListingResponse> listings = listingPage.getContent().stream()
                .map(listingMapper::toListingResponse)
                .collect(Collectors.toList());

        return PageResponse.<ListingResponse>builder()
                .content(listings)
                .pageNumber(listingPage.getNumber())
                .pageSize(listingPage.getSize())
                .totalElements(listingPage.getTotalElements())
                .totalPages(listingPage.getTotalPages())
                .last(listingPage.isLast())
                .first(listingPage.isFirst())
                .build();
    }

    /**
     * Get listing details by ID
     * Non-admin users can only view AVAILABLE listings
     * Admins can view all listings
     */
    @Transactional(readOnly = true)
    public ListingResponse getListingById(Long id) {
        Listing listing = listingRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check permissions - non-admin users cannot view DELETED listings
        // Owners can view their own listings in SOLD, RESERVED, PENDING_APPROVAL statuses
        // but NOT DELETED (as it was removed by admin)
        boolean isAdmin = false;
        boolean isOwner = false;
        try {
            isAdmin = securityContextHelper.isAdmin();
            User currentUser = securityContextHelper.getCurrentUser();
            isOwner = listing.getSeller().getId().equals(currentUser.getId());
        } catch (Exception e) {
            // User not authenticated - allow viewing only AVAILABLE listings
            log.debug("User not authenticated, restricting to AVAILABLE listings only");
        }

        // DELETED listings can only be viewed by admins
        if (listing.getStatus() == ListingStatus.DELETED && !isAdmin) {
            throw new RuntimeException("Listing is not available");
        }

        // Non-owners can only view AVAILABLE listings
        if (!isAdmin && !isOwner && listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new RuntimeException("Listing is not available");
        }

        // Increment view count for AVAILABLE listings
        if (listing.getStatus() == ListingStatus.AVAILABLE) {
            listing.incrementViews();
            listingRepository.save(listing);
        }

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Create new listing (Seller)
     * Regular users: status = PENDING_APPROVAL
     * Admin users: status = AVAILABLE (auto-approved)
     */
    @Transactional
    public ListingResponse createListing(CreateListingRequest request) {
        User currentUser = securityContextHelper.getCurrentUser();
        boolean isAdmin = securityContextHelper.isAdmin();

        // Verify category exists
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId()));

        if (!category.getIsActive()) {
            throw new RuntimeException("Category is not active");
        }

        // Verify course exists if provided
        Course course = null;
        if (request.getCourseId() != null) {
            course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found with id: " + request.getCourseId()));
            if (!course.getIsActive()) {
                throw new RuntimeException("Course is not active");
            }
        }

        // Set status: PENDING_APPROVAL for regular users, AVAILABLE for admins
        ListingStatus initialStatus = isAdmin ? ListingStatus.AVAILABLE : ListingStatus.PENDING_APPROVAL;

        Listing listing = Listing.builder()
                .seller(currentUser)
                .category(category)
                .course(course)
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .condition(request.getCondition())
                .status(initialStatus)
                .images(new ArrayList<>())
                .tags(request.getTags() != null ? request.getTags() : new ArrayList<>())
                .location(request.getLocation())
                .isNegotiable(request.getIsNegotiable() != null ? request.getIsNegotiable() : true)
                .expiresAt(request.getExpiresAt())
                .viewsCount(0)
                .favoritesCount(0)
                .build();

        listing = listingRepository.save(listing);
        log.info("Listing created: {} (ID: {}) by user {} with status: {}", 
                listing.getTitle(), listing.getId(), currentUser.getEmail(), initialStatus);

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Update listing (Owner)
     */
    @Transactional
    public ListingResponse updateListing(Long id, UpdateListingRequest request) {
        User currentUser = securityContextHelper.getCurrentUser();
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check ownership
        if (!listing.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied: You can only update your own listings");
        }

        // Update fields if provided
        if (request.getTitle() != null) {
            listing.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            listing.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            listing.setPrice(request.getPrice());
        }
        if (request.getCondition() != null) {
            listing.setCondition(request.getCondition());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            listing.setCategory(category);
        }
        if (request.getCourseId() != null) {
            Course course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found"));
            listing.setCourse(course);
        } else if (request.getCourseId() == null && listing.getCourse() != null) {
            // Remove course association
            listing.setCourse(null);
        }
        if (request.getTags() != null) {
            listing.setTags(request.getTags());
        }
        if (request.getLocation() != null) {
            listing.setLocation(request.getLocation());
        }
        if (request.getIsNegotiable() != null) {
            listing.setIsNegotiable(request.getIsNegotiable());
        }
        if (request.getExpiresAt() != null) {
            listing.setExpiresAt(request.getExpiresAt());
        }

        listing = listingRepository.save(listing);
        log.info("Listing updated: {} (ID: {})", listing.getTitle(), listing.getId());

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Delete listing (Owner, Admin)
     * Admin can delete any listing
     */
    @Transactional
    public void deleteListing(Long id) {
        User currentUser = securityContextHelper.getCurrentUser();
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check ownership or admin
        boolean isOwner = listing.getSeller().getId().equals(currentUser.getId());
        boolean isAdmin = securityContextHelper.isAdmin();
        
        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Access denied: You can only delete your own listings");
        }

        // Soft delete
        listing.setStatus(ListingStatus.DELETED);
        listingRepository.save(listing);
        log.info("Listing deleted: {} (ID: {}) by user {}", listing.getTitle(), listing.getId(), currentUser.getEmail());
    }

    /**
     * Upload listing images (multipart)
     * Note: S3 integration will be added later. For now, accepts image URLs.
     */
    @Transactional
    public ListingResponse uploadListingImages(Long id, List<String> imageUrls) {
        User currentUser = securityContextHelper.getCurrentUser();
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check ownership
        if (!listing.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied: You can only update your own listings");
        }

        // Add new images to existing ones
        List<String> existingImages = listing.getImages() != null ? listing.getImages() : new ArrayList<>();
        existingImages.addAll(imageUrls);
        listing.setImages(existingImages);

        listing = listingRepository.save(listing);
        log.info("Images uploaded for listing: {} (ID: {})", listing.getTitle(), listing.getId());

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Delete specific image (Owner)
     */
    @Transactional
    public ListingResponse deleteListingImage(Long id, String imageUrl) {
        User currentUser = securityContextHelper.getCurrentUser();
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check ownership
        if (!listing.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied: You can only update your own listings");
        }

        // Remove image
        List<String> images = listing.getImages() != null ? listing.getImages() : new ArrayList<>();
        images.remove(imageUrl);
        listing.setImages(images);

        listing = listingRepository.save(listing);
        log.info("Image deleted from listing: {} (ID: {})", listing.getTitle(), listing.getId());

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Set primary image (Owner)
     */
    @Transactional
    public ListingResponse setPrimaryImage(Long id, String imageUrl) {
        User currentUser = securityContextHelper.getCurrentUser();
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check ownership
        if (!listing.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied: You can only update your own listings");
        }

        // Move image to first position
        List<String> images = listing.getImages() != null ? listing.getImages() : new ArrayList<>();
        if (images.contains(imageUrl)) {
            images.remove(imageUrl);
            images.add(0, imageUrl);
            listing.setImages(images);
            listing = listingRepository.save(listing);
            log.info("Primary image set for listing: {} (ID: {})", listing.getTitle(), listing.getId());
        } else {
            throw new RuntimeException("Image not found in listing");
        }

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Mark listing as sold (Owner)
     */
    @Transactional
    public ListingResponse markAsSold(Long id) {
        User currentUser = securityContextHelper.getCurrentUser();
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check ownership
        if (!listing.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied: You can only update your own listings");
        }

        listing.setStatus(ListingStatus.SOLD);
        listing.setSoldAt(LocalDateTime.now());
        listing = listingRepository.save(listing);
        log.info("Listing marked as sold: {} (ID: {})", listing.getTitle(), listing.getId());

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Reactivate sold/expired listing (Owner)
     */
    @Transactional
    public ListingResponse reactivateListing(Long id) {
        User currentUser = securityContextHelper.getCurrentUser();
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Check ownership
        if (!listing.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied: You can only update your own listings");
        }

        if (listing.getStatus() != ListingStatus.SOLD && listing.getStatus() != ListingStatus.EXPIRED) {
            throw new RuntimeException("Listing is not sold or expired");
        }

        listing.setStatus(ListingStatus.AVAILABLE);
        listing.setSoldAt(null);
        listing = listingRepository.save(listing);
        log.info("Listing reactivated: {} (ID: {})", listing.getTitle(), listing.getId());

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Get current user's listings
     */
    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> getMyListings(int page, int size) {
        User currentUser = securityContextHelper.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Listing> listingPage = listingRepository.findBySellerIdExcludingDeleted(currentUser.getId(), pageable);

        List<ListingResponse> listings = listingPage.getContent().stream()
                .map(listingMapper::toListingResponse)
                .collect(Collectors.toList());

        return PageResponse.<ListingResponse>builder()
                .content(listings)
                .pageNumber(listingPage.getNumber())
                .pageSize(listingPage.getSize())
                .totalElements(listingPage.getTotalElements())
                .totalPages(listingPage.getTotalPages())
                .last(listingPage.isLast())
                .first(listingPage.isFirst())
                .build();
    }

    /**
     * Get pending listings for approval (Admin only)
     */
    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> getPendingListings(int page, int size) {
        securityContextHelper.requireAdmin();

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
        Page<Listing> listingPage = listingRepository.findByStatusOrderByCreatedAtAsc(
                ListingStatus.PENDING_APPROVAL, pageable);

        List<ListingResponse> listings = listingPage.getContent().stream()
                .map(listingMapper::toListingResponse)
                .collect(Collectors.toList());

        return PageResponse.<ListingResponse>builder()
                .content(listings)
                .pageNumber(listingPage.getNumber())
                .pageSize(listingPage.getSize())
                .totalElements(listingPage.getTotalElements())
                .totalPages(listingPage.getTotalPages())
                .last(listingPage.isLast())
                .first(listingPage.isFirst())
                .build();
    }

    /**
     * Approve listing (Admin only)
     */
    @Transactional
    public ListingResponse approveListing(Long id) {
        User admin = securityContextHelper.getCurrentUser();
        securityContextHelper.requireAdmin();

        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        if (listing.getStatus() != ListingStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Listing is not pending approval. Current status: " + listing.getStatus());
        }

        listing.setStatus(ListingStatus.AVAILABLE);
        listing = listingRepository.save(listing);

        log.info("Listing {} approved by admin {}", listing.getId(), admin.getEmail());

        return listingMapper.toListingResponse(listing);
    }

    /**
     * Reject listing (Admin only)
     */
    @Transactional
    public ListingResponse rejectListing(Long id, String rejectionReason) {
        User admin = securityContextHelper.getCurrentUser();
        securityContextHelper.requireAdmin();

        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        if (listing.getStatus() != ListingStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Listing is not pending approval. Current status: " + listing.getStatus());
        }

        listing.setStatus(ListingStatus.REJECTED);
        listing = listingRepository.save(listing);

        log.info("Listing {} rejected by admin {} with reason: {}", listing.getId(), admin.getEmail(), rejectionReason);

        return listingMapper.toListingResponse(listing);
    }
}

