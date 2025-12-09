package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CreateListingRequest;
import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.UpdateListingRequest;
import com.campusmarketplace.application.mapper.ListingMapper;
import com.campusmarketplace.domain.entity.*;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.campusmarketplace.domain.repository.ListingRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListingService Unit Tests")
class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ListingMapper listingMapper;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private ListingService listingService;

    private User testSeller;
    private Category testCategory;
    private Course testCourse;
    private Listing testListing;
    private ListingResponse listingResponse;
    private CreateListingRequest createRequest;

    @BeforeEach
    void setUp() {
        testSeller = User.builder()
                .id(1L)
                .email("seller@test.edu")
                .firstName("John")
                .lastName("Seller")
                .role(UserRole.STUDENT)
                .build();

        testCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .slug("electronics")
                .isActive(true)
                .build();

        testCourse = Course.builder()
                .id(1L)
                .courseCode("CSE114")
                .courseName("Introduction to Programming")
                .isActive(true)
                .build();

        testListing = Listing.builder()
                .id(1L)
                .seller(testSeller)
                .category(testCategory)
                .title("MacBook Pro 2023")
                .description("Excellent condition laptop")
                .price(new BigDecimal("1500.00"))
                .condition(Listing.ItemCondition.LIKE_NEW)
                .status(Listing.ListingStatus.AVAILABLE)
                .images(Arrays.asList("image1.jpg", "image2.jpg"))
                .tags(Arrays.asList("laptop", "macbook"))
                .viewsCount(10)
                .favoritesCount(5)
                .isNegotiable(true)
                .createdAt(LocalDateTime.now())
                .build();

        listingResponse = ListingResponse.builder()
                .id(1L)
                .title("MacBook Pro 2023")
                .description("Excellent condition laptop")
                .price(new BigDecimal("1500.00"))
                .condition(Listing.ItemCondition.LIKE_NEW)
                .status(Listing.ListingStatus.AVAILABLE)
                .sellerId(1L)
                .sellerName("John Seller")
                .categoryId(1L)
                .categoryName("Electronics")
                .build();

        createRequest = CreateListingRequest.builder()
                .title("iPhone 15")
                .description("Brand new iPhone 15")
                .price(new BigDecimal("999.00"))
                .condition(Listing.ItemCondition.NEW)
                .categoryId(1L)
                .courseId(1L)
                .tags(Arrays.asList("phone", "iphone"))
                .location("Campus Library")
                .isNegotiable(false)
                .build();
    }

    @Test
    @DisplayName("Should get all listings with pagination (only AVAILABLE for non-admin)")
    void testGetAllListings() {
        // Given
        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        when(securityContextHelper.isAdmin()).thenReturn(false);
        when(listingRepository.findActiveListings(any(Pageable.class))).thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        PageResponse<ListingResponse> result = listingService.getAllListings(
                null, null, null, null, null, null, null, "createdAt", "desc", 0, 20
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(securityContextHelper).isAdmin();
        verify(listingRepository).findActiveListings(any(Pageable.class));
    }

    @Test
    @DisplayName("Should get listing by ID and increment views")
    void testGetListingById() {
        // Given
        when(securityContextHelper.isAdmin()).thenReturn(false);
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findByIdWithRelations(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.getListingById(1L);

        // Then
        assertNotNull(result);
        assertEquals(11, testListing.getViewsCount()); // 10 + 1
        verify(listingRepository).findByIdWithRelations(1L);
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should create listing with PENDING_APPROVAL status for regular users")
    void testCreateListing() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(securityContextHelper.isAdmin()).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
        when(listingRepository.save(any(Listing.class))).thenAnswer(invocation -> {
            Listing listing = invocation.getArgument(0);
            listing.setId(1L);
            return listing;
        });
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.createListing(createRequest);

        // Then
        assertNotNull(result);
        verify(securityContextHelper).getCurrentUser();
        verify(securityContextHelper).isAdmin();
        verify(categoryRepository).findById(1L);
        verify(courseRepository).findById(1L);
        verify(listingRepository).save(argThat(listing -> 
            listing.getStatus() == Listing.ListingStatus.PENDING_APPROVAL));
    }

    @Test
    @DisplayName("Should create listing with AVAILABLE status for admin users")
    void testCreateListingAsAdmin() {
        // Given
        User admin = User.builder().id(2L).role(UserRole.ADMIN).build();
        when(securityContextHelper.getCurrentUser()).thenReturn(admin);
        when(securityContextHelper.isAdmin()).thenReturn(true);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
        when(listingRepository.save(any(Listing.class))).thenAnswer(invocation -> {
            Listing listing = invocation.getArgument(0);
            listing.setId(1L);
            return listing;
        });
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.createListing(createRequest);

        // Then
        assertNotNull(result);
        verify(securityContextHelper).isAdmin();
        verify(listingRepository).save(argThat(listing -> 
            listing.getStatus() == Listing.ListingStatus.AVAILABLE));
    }

    @Test
    @DisplayName("Should throw exception when category not found")
    void testCreateListingCategoryNotFound() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        CreateListingRequest request = CreateListingRequest.builder()
                .title("Test")
                .description("Test description")
                .price(new BigDecimal("100.00"))
                .condition(Listing.ItemCondition.NEW)
                .categoryId(999L)
                .build();

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            listingService.createListing(request);
        });

        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(listingRepository, never()).save(any(Listing.class));
    }

    @Test
    @DisplayName("Should update listing successfully")
    void testUpdateListing() {
        // Given
        UpdateListingRequest request = UpdateListingRequest.builder()
                .title("Updated Title")
                .price(new BigDecimal("1200.00"))
                .build();

        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.updateListing(1L, request);

        // Then
        assertNotNull(result);
        assertEquals("Updated Title", testListing.getTitle());
        verify(securityContextHelper).getCurrentUser();
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should throw exception when updating other user's listing")
    void testUpdateListingUnauthorized() {
        // Given
        User otherUser = User.builder().id(2L).build();
        UpdateListingRequest request = UpdateListingRequest.builder().title("Updated").build();

        when(securityContextHelper.getCurrentUser()).thenReturn(otherUser);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            listingService.updateListing(1L, request);
        });

        assertEquals("Access denied: You can only update your own listings", exception.getMessage());
        verify(listingRepository, never()).save(any(Listing.class));
    }

    @Test
    @DisplayName("Should delete listing (owner)")
    void testDeleteListingAsOwner() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);

        // When
        listingService.deleteListing(1L);

        // Then
        assertEquals(Listing.ListingStatus.DELETED, testListing.getStatus());
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should delete listing (admin)")
    void testDeleteListingAsAdmin() {
        // Given
        User admin = User.builder().id(2L).role(UserRole.ADMIN).build();
        when(securityContextHelper.getCurrentUser()).thenReturn(admin);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);

        // When
        listingService.deleteListing(1L);

        // Then
        assertEquals(Listing.ListingStatus.DELETED, testListing.getStatus());
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should upload listing images")
    void testUploadListingImages() {
        // Given
        List<String> newImages = Arrays.asList("image3.jpg", "image4.jpg");
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.uploadListingImages(1L, newImages);

        // Then
        assertNotNull(result);
        assertEquals(4, testListing.getImages().size()); // 2 existing + 2 new
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should delete listing image")
    void testDeleteListingImage() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.deleteListingImage(1L, "image1.jpg");

        // Then
        assertNotNull(result);
        assertEquals(1, testListing.getImages().size());
        assertFalse(testListing.getImages().contains("image1.jpg"));
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should set primary image")
    void testSetPrimaryImage() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.setPrimaryImage(1L, "image2.jpg");

        // Then
        assertNotNull(result);
        assertEquals("image2.jpg", testListing.getImages().get(0)); // Should be first
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should mark listing as sold")
    void testMarkAsSold() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.markAsSold(1L);

        // Then
        assertNotNull(result);
        assertEquals(Listing.ListingStatus.SOLD, testListing.getStatus());
        assertNotNull(testListing.getSoldAt());
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should reactivate sold listing")
    void testReactivateListing() {
        // Given
        testListing.setStatus(Listing.ListingStatus.SOLD);
        testListing.setSoldAt(LocalDateTime.now());
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(testListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.reactivateListing(1L);

        // Then
        assertNotNull(result);
        assertEquals(Listing.ListingStatus.AVAILABLE, testListing.getStatus());
        assertNull(testListing.getSoldAt());
        verify(listingRepository).save(testListing);
    }

    @Test
    @DisplayName("Should throw exception when reactivating non-sold listing")
    void testReactivateListingNotSold() {
        // Given
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            listingService.reactivateListing(1L);
        });

        assertEquals("Listing is not sold or expired", exception.getMessage());
        verify(listingRepository, never()).save(any(Listing.class));
    }

    @Test
    @DisplayName("Should get current user's listings")
    void testGetMyListings() {
        // Given
        List<Listing> listings = Arrays.asList(testListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        when(securityContextHelper.getCurrentUser()).thenReturn(testSeller);
        when(listingRepository.findBySellerIdOrderByCreatedAtDesc(1L, any(Pageable.class))).thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        PageResponse<ListingResponse> result = listingService.getMyListings(0, 20);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(securityContextHelper).getCurrentUser();
        verify(listingRepository).findBySellerIdOrderByCreatedAtDesc(1L, any(Pageable.class));
    }

    // Admin approval workflow tests

    @Test
    @DisplayName("Should get pending listings for admin")
    void testGetPendingListings() {
        // Given
        Listing pendingListing = Listing.builder()
                .id(2L)
                .title("Pending Listing")
                .status(Listing.ListingStatus.PENDING_APPROVAL)
                .build();
        List<Listing> listings = Arrays.asList(pendingListing);
        Page<Listing> listingPage = new PageImpl<>(listings, PageRequest.of(0, 20), 1);
        
        User admin = User.builder().id(3L).role(UserRole.ADMIN).build();
        when(securityContextHelper.getCurrentUser()).thenReturn(admin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(listingRepository.findByStatusOrderByCreatedAtAsc(
                Listing.ListingStatus.PENDING_APPROVAL, any(Pageable.class))).thenReturn(listingPage);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        PageResponse<ListingResponse> result = listingService.getPendingListings(0, 20);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(securityContextHelper).requireAdmin();
    }

    @Test
    @DisplayName("Should approve pending listing")
    void testApproveListing() {
        // Given
        Listing pendingListing = Listing.builder()
                .id(2L)
                .title("Pending Listing")
                .status(Listing.ListingStatus.PENDING_APPROVAL)
                .build();
        
        User admin = User.builder().id(3L).role(UserRole.ADMIN).build();
        when(securityContextHelper.getCurrentUser()).thenReturn(admin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(listingRepository.findById(2L)).thenReturn(Optional.of(pendingListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(pendingListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.approveListing(2L);

        // Then
        assertNotNull(result);
        assertEquals(Listing.ListingStatus.AVAILABLE, pendingListing.getStatus());
        verify(securityContextHelper).requireAdmin();
        verify(listingRepository).save(pendingListing);
    }

    @Test
    @DisplayName("Should reject pending listing")
    void testRejectListing() {
        // Given
        Listing pendingListing = Listing.builder()
                .id(2L)
                .title("Pending Listing")
                .status(Listing.ListingStatus.PENDING_APPROVAL)
                .build();
        
        User admin = User.builder().id(3L).role(UserRole.ADMIN).build();
        when(securityContextHelper.getCurrentUser()).thenReturn(admin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(listingRepository.findById(2L)).thenReturn(Optional.of(pendingListing));
        when(listingRepository.save(any(Listing.class))).thenReturn(pendingListing);
        when(listingMapper.toListingResponse(any(Listing.class))).thenReturn(listingResponse);

        // When
        ListingResponse result = listingService.rejectListing(2L, "Inappropriate content");

        // Then
        assertNotNull(result);
        assertEquals(Listing.ListingStatus.REJECTED, pendingListing.getStatus());
        verify(securityContextHelper).requireAdmin();
        verify(listingRepository).save(pendingListing);
    }

    @Test
    @DisplayName("Should throw exception when approving non-pending listing")
    void testApproveNonPendingListing() {
        // Given
        User admin = User.builder().id(3L).role(UserRole.ADMIN).build();
        when(securityContextHelper.getCurrentUser()).thenReturn(admin);
        doNothing().when(securityContextHelper).requireAdmin();
        when(listingRepository.findById(1L)).thenReturn(Optional.of(testListing));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            listingService.approveListing(1L);
        });
        assertTrue(exception.getMessage().contains("not pending approval"));
        verify(listingRepository, never()).save(any(Listing.class));
    }
}

