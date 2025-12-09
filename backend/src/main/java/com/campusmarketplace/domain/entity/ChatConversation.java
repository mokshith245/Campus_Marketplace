package com.campusmarketplace.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ChatConversation entity - represents a conversation between buyer and seller about a listing
 */
@Entity
@Table(name = "chat_conversations", indexes = {
    @Index(name = "idx_conversation_listing", columnList = "listing_id"),
    @Index(name = "idx_conversation_buyer", columnList = "buyer_id"),
    @Index(name = "idx_conversation_seller", columnList = "seller_id"),
    @Index(name = "idx_conversation_updated", columnList = "updated_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatConversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(name = "last_message", columnDefinition = "TEXT")
    private String lastMessage;

    @Column(name = "last_message_sender_id")
    private Long lastMessageSenderId;

    @Column(name = "unread_count_buyer")
    @Builder.Default
    private Integer unreadCountBuyer = 0;

    @Column(name = "unread_count_seller")
    @Builder.Default
    private Integer unreadCountSeller = 0;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private ConversationStatus status = ConversationStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ChatMessage> messages = new ArrayList<>();

    public enum ConversationStatus {
        ACTIVE,
        ARCHIVED,
        BLOCKED
    }

    // Helper methods
    public void incrementUnreadCount(Long userId) {
        if (userId.equals(buyer.getId())) {
            this.unreadCountBuyer++;
        } else if (userId.equals(seller.getId())) {
            this.unreadCountSeller++;
        }
    }

    public void resetUnreadCount(Long userId) {
        if (userId.equals(buyer.getId())) {
            this.unreadCountBuyer = 0;
        } else if (userId.equals(seller.getId())) {
            this.unreadCountSeller = 0;
        }
    }

    public Integer getUnreadCountForUser(Long userId) {
        if (userId.equals(buyer.getId())) {
            return unreadCountBuyer;
        } else if (userId.equals(seller.getId())) {
            return unreadCountSeller;
        }
        return 0;
    }
}
