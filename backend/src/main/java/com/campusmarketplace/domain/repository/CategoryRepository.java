package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Find by slug
    Optional<Category> findBySlug(String slug);

    // Find all active categories
    @Query("SELECT c FROM Category c WHERE c.isActive = true ORDER BY c.displayOrder ASC, c.name ASC")
    List<Category> findAllActive();

    // Find root categories (no parent)
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.isActive = true ORDER BY c.displayOrder ASC, c.name ASC")
    List<Category> findRootCategories();

    // Find children of a category
    @Query("SELECT c FROM Category c WHERE c.parent.id = :parentId AND c.isActive = true ORDER BY c.displayOrder ASC, c.name ASC")
    List<Category> findChildrenByParentId(@Param("parentId") Long parentId);

    // Find by parent category
    List<Category> findByParentAndIsActiveTrueOrderByDisplayOrderAscNameAsc(Category parent);

    // Check if category exists by slug
    boolean existsBySlug(String slug);

    // Count listings in category (will be used when listings are implemented)
    // @Query("SELECT COUNT(l) FROM Listing l WHERE l.category.id = :categoryId AND l.status = 'ACTIVE'")
    // long countActiveListingsByCategoryId(@Param("categoryId") Long categoryId);
}

