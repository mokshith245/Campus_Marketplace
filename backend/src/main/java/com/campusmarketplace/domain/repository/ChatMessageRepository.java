package com.campusmarketplace.domain.repository;

import com.campusmarketplace.domain.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Find messages by conversation with pagination
    @Query("SELECT m FROM ChatMessage m " +
           "LEFT JOIN FETCH m.sender " +
           "WHERE m.conversation.id = :conversationId " +
           "ORDER BY m.createdAt ASC")
    Page<ChatMessage> findByConversationId(@Param("conversationId") Long conversationId, 
                                            Pageable pageable);

    // Count unread messages in a conversation for a specific user
    @Query("SELECT COUNT(m) FROM ChatMessage m " +
           "WHERE m.conversation.id = :conversationId " +
           "AND m.sender.id != :userId " +
           "AND m.isRead = false")
    long countUnreadMessages(@Param("conversationId") Long conversationId, 
                             @Param("userId") Long userId);

    // Mark all messages as read in a conversation for a user
    @Modifying
    @Query("UPDATE ChatMessage m SET m.isRead = true, m.readAt = CURRENT_TIMESTAMP " +
           "WHERE m.conversation.id = :conversationId " +
           "AND m.sender.id != :userId " +
           "AND m.isRead = false")
    int markAllAsRead(@Param("conversationId") Long conversationId, 
                      @Param("userId") Long userId);
}
