package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.FavoriteResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.mapper.FavoriteMapper;
import com.campusmarketplace.domain.entity.Favorite;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.repository.FavoriteRepository;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FavoriteService Unit Tests")
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private FavoriteMapper favoriteMapper;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private FavoriteService favoriteService;

    private User testUser;
    private Favorite testFavorite;
    private FavoriteResponse testFavoriteResponse;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@test.edu")
                .role(UserRole.STUDENT)
                .build();

        testFavorite = Favorite.builder()
                .id(1L)
                .user(testUser)
                .productId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        testFavoriteResponse = FavoriteResponse.builder()
                .id(1L)
                .userId(1L)
                .listingId(100L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should get user's favorites with pagination")
    void testGetUserFavorites() {
        // Given
        List<Favorite> favorites = Arrays.asList(testFavorite);
        List<FavoriteResponse> responses = Arrays.asList(testFavoriteResponse);
        Page<Favorite> favoritePage = new PageImpl<>(favorites, PageRequest.of(0, 20), 1);

        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(favoriteRepository.findByUserIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class)))
                .thenReturn(favoritePage);
        when(favoriteMapper.toFavoriteResponse(any(Favorite.class))).thenReturn(testFavoriteResponse);

        // When
        PageResponse<FavoriteResponse> result = favoriteService.getUserFavorites(0, 20);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        verify(securityContextHelper).getCurrentUser();
        verify(favoriteRepository).findByUserIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class));
    }

    @Test
    @DisplayName("Should add listing to favorites")
    void testAddFavorite() {
        // Given
        Long listingId = 100L;

        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(favoriteRepository.existsByUserIdAndProductId(1L, listingId)).thenReturn(false);
        when(favoriteRepository.save(any(Favorite.class))).thenReturn(testFavorite);
        when(favoriteMapper.toFavoriteResponse(any(Favorite.class))).thenReturn(testFavoriteResponse);

        // When
        FavoriteResponse result = favoriteService.addFavorite(listingId);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.getListingId());
        verify(securityContextHelper).getCurrentUser();
        verify(favoriteRepository).existsByUserIdAndProductId(1L, listingId);
        verify(favoriteRepository).save(any(Favorite.class));
    }

    @Test
    @DisplayName("Should throw exception when adding duplicate favorite")
    void testAddFavoriteDuplicate() {
        // Given
        Long listingId = 100L;

        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(favoriteRepository.existsByUserIdAndProductId(1L, listingId)).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            favoriteService.addFavorite(listingId);
        });

        assertEquals("Listing is already in favorites", exception.getMessage());
        verify(securityContextHelper).getCurrentUser();
        verify(favoriteRepository).existsByUserIdAndProductId(1L, listingId);
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    @Test
    @DisplayName("Should remove favorite")
    void testRemoveFavorite() {
        // Given
        Long listingId = 100L;

        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(favoriteRepository.findByUserIdAndProductId(1L, listingId))
                .thenReturn(Optional.of(testFavorite));
        doNothing().when(favoriteRepository).delete(any(Favorite.class));

        // When
        favoriteService.removeFavorite(listingId);

        // Then
        verify(securityContextHelper).getCurrentUser();
        verify(favoriteRepository).findByUserIdAndProductId(1L, listingId);
        verify(favoriteRepository).delete(testFavorite);
    }

    @Test
    @DisplayName("Should throw exception when removing non-existent favorite")
    void testRemoveFavoriteNotFound() {
        // Given
        Long listingId = 100L;

        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(favoriteRepository.findByUserIdAndProductId(1L, listingId))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            favoriteService.removeFavorite(listingId);
        });

        assertEquals("Favorite not found", exception.getMessage());
        verify(securityContextHelper).getCurrentUser();
        verify(favoriteRepository).findByUserIdAndProductId(1L, listingId);
        verify(favoriteRepository, never()).delete(any(Favorite.class));
    }

    @Test
    @DisplayName("Should check if listing is favorited - true")
    void testIsFavoritedTrue() {
        // Given
        Long listingId = 100L;

        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(favoriteRepository.existsByUserIdAndProductId(1L, listingId)).thenReturn(true);

        // When
        boolean result = favoriteService.isFavorited(listingId);

        // Then
        assertTrue(result);
        verify(securityContextHelper).getCurrentUser();
        verify(favoriteRepository).existsByUserIdAndProductId(1L, listingId);
    }

    @Test
    @DisplayName("Should check if listing is favorited - false")
    void testIsFavoritedFalse() {
        // Given
        Long listingId = 100L;

        when(securityContextHelper.getCurrentUser()).thenReturn(testUser);
        when(favoriteRepository.existsByUserIdAndProductId(1L, listingId)).thenReturn(false);

        // When
        boolean result = favoriteService.isFavorited(listingId);

        // Then
        assertFalse(result);
        verify(securityContextHelper).getCurrentUser();
        verify(favoriteRepository).existsByUserIdAndProductId(1L, listingId);
    }
}

