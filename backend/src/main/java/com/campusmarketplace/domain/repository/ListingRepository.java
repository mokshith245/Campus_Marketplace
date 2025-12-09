package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.entity.Listing.ItemCondition;
import com.campusmarketplace.domain.entity.Listing.ListingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {

    // Find by ID with eager fetch of relationships
    @Query("SELECT l FROM Listing l " +
           "LEFT JOIN FETCH l.seller " +
           "LEFT JOIN FETCH l.category " +
           "LEFT JOIN FETCH l.course " +
           "WHERE l.id = :id")
    Optional<Listing> findByIdWithRelations(@Param("id") Long id);

    // Find by seller
    Page<Listing> findBySellerIdOrderByCreatedAtDesc(Long sellerId, Pageable pageable);
    
    // Find by seller excluding deleted
    @Query("SELECT l FROM Listing l WHERE l.seller.id = :sellerId AND l.status != 'DELETED' ORDER BY l.createdAt DESC")
    Page<Listing> findBySellerIdExcludingDeleted(@Param("sellerId") Long sellerId, Pageable pageable);

    // Find by category
    Page<Listing> findByCategoryIdAndStatus(Long categoryId, ListingStatus status, Pageable pageable);

    // Find by course
    Page<Listing> findByCourseIdAndStatus(Long courseId, ListingStatus status, Pageable pageable);

    // Find active listings
    @Query("SELECT l FROM Listing l WHERE l.status = 'AVAILABLE' ORDER BY l.createdAt DESC")
    Page<Listing> findActiveListings(Pageable pageable);

    // Full-text search
    @Query(value = "SELECT * FROM products WHERE search_vector @@ plainto_tsquery('english', :query) " +
                   "AND status = 'AVAILABLE' ORDER BY ts_rank(search_vector, plainto_tsquery('english', :query)) DESC",
           nativeQuery = true,
           countQuery = "SELECT COUNT(*) FROM products WHERE search_vector @@ plainto_tsquery('english', :query) AND status = 'AVAILABLE'")
    Page<Listing> searchByText(@Param("query") String query, Pageable pageable);

    // Advanced search with filters
    @Query(value = "SELECT * FROM products p WHERE " +
           "(:categoryId IS NULL OR p.category_id = :categoryId) AND " +
           "(:courseId IS NULL OR p.course_id = :courseId) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:condition IS NULL OR p.condition::text = :condition) AND " +
           "(:status IS NULL OR p.status::text = :status) AND " +
           "(:search IS NULL OR p.title ILIKE CONCAT('%', :search, '%') OR p.description ILIKE CONCAT('%', :search, '%')) " +
           "ORDER BY p.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM products p WHERE " +
           "(:categoryId IS NULL OR p.category_id = :categoryId) AND " +
           "(:courseId IS NULL OR p.course_id = :courseId) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:condition IS NULL OR p.condition::text = :condition) AND " +
           "(:status IS NULL OR p.status::text = :status) AND " +
           "(:search IS NULL OR p.title ILIKE CONCAT('%', :search, '%') OR p.description ILIKE CONCAT('%', :search, '%'))",
           nativeQuery = true)
    Page<Listing> searchWithFilters(
            @Param("categoryId") Long categoryId,
            @Param("courseId") Long courseId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("condition") String condition,
            @Param("status") String status,
            @Param("search") String search,
            Pageable pageable
    );

    // Count by category
    long countByCategoryIdAndStatus(Long categoryId, ListingStatus status);

    // Count by course
    long countByCourseIdAndStatus(Long courseId, ListingStatus status);

    // Find featured listings
    @Query("SELECT l FROM Listing l WHERE l.isFeatured = true AND l.status = 'AVAILABLE' ORDER BY l.createdAt DESC")
    List<Listing> findFeaturedListings(Pageable pageable);

    // Find listings by status (for admin approval workflow)
    Page<Listing> findByStatusOrderByCreatedAtAsc(ListingStatus status, Pageable pageable);
}

