package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.ChatConversation;
import com.campusmarketplace.domain.entity.ChatConversation.ConversationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {

    // Find conversation by listing and buyer with eager loading
    @Query("SELECT c FROM ChatConversation c " +
           "LEFT JOIN FETCH c.listing " +
           "LEFT JOIN FETCH c.buyer " +
           "LEFT JOIN FETCH c.seller " +
           "WHERE c.listing.id = :listingId AND c.buyer.id = :buyerId")
    Optional<ChatConversation> findByListingIdAndBuyerId(@Param("listingId") Long listingId, 
                                                          @Param("buyerId") Long buyerId);

    // Find conversation by listing and seller with eager loading
    @Query("SELECT c FROM ChatConversation c " +
           "LEFT JOIN FETCH c.listing " +
           "LEFT JOIN FETCH c.buyer " +
           "LEFT JOIN FETCH c.seller " +
           "WHERE c.listing.id = :listingId AND c.seller.id = :sellerId")
    Optional<ChatConversation> findByListingIdAndSellerId(@Param("listingId") Long listingId, 
                                                           @Param("sellerId") Long sellerId);

    // Find all conversations for a user (as buyer or seller)
    @Query("SELECT DISTINCT c FROM ChatConversation c " +
           "LEFT JOIN FETCH c.listing " +
           "LEFT JOIN FETCH c.buyer " +
           "LEFT JOIN FETCH c.seller " +
           "WHERE (c.buyer.id = :userId OR c.seller.id = :userId) " +
           "AND c.status = :status " +
           "ORDER BY c.updatedAt DESC")
    Page<ChatConversation> findByUserIdAndStatus(@Param("userId") Long userId,
                                                  @Param("status") ConversationStatus status,
                                                  Pageable pageable);

    // Count unread conversations for user
    @Query("SELECT COUNT(c) FROM ChatConversation c " +
           "WHERE ((c.buyer.id = :userId AND c.unreadCountBuyer > 0) " +
           "OR (c.seller.id = :userId AND c.unreadCountSeller > 0)) " +
           "AND c.status = 'ACTIVE'")
    long countUnreadConversations(@Param("userId") Long userId);

    // Find conversation by ID with eager loading
    @Query("SELECT c FROM ChatConversation c " +
           "LEFT JOIN FETCH c.listing " +
           "LEFT JOIN FETCH c.buyer " +
           "LEFT JOIN FETCH c.seller " +
           "WHERE c.id = :id")
    Optional<ChatConversation> findByIdWithRelations(@Param("id") Long id);
}
