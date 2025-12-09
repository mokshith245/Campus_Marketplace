package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // Find favorite by user and product
    Optional<Favorite> findByUserIdAndProductId(Long userId, Long productId);

    // Check if favorite exists
    boolean existsByUserIdAndProductId(Long userId, Long productId);

    // Find all favorites for a user (paginated)
    @Query("SELECT f FROM Favorite f WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    Page<Favorite> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

    // Count favorites for a user
    long countByUserId(Long userId);

    // Count favorites for a product/listing
    long countByProductId(Long productId);

    // Delete favorite by user and product
    void deleteByUserIdAndProductId(Long userId, Long productId);
}

