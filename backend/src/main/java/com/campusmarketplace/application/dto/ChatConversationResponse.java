package com.campusmarketplace.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatConversationResponse {
    private Long id;
    private Long listingId;
    private String listingTitle;
    private String listingImage;
    private Long buyerId;
    private String buyerName;
    private Long sellerId;
    private String sellerName;
    private String lastMessage;
    private Long lastMessageSenderId;
    private Integer unreadCount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
