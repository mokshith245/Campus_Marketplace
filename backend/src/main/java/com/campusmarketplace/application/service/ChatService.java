package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.ChatConversationResponse;
import com.campusmarketplace.application.dto.ChatMessageResponse;
import com.campusmarketplace.application.dto.SendMessageRequest;
import com.campusmarketplace.domain.entity.*;
import com.campusmarketplace.domain.repository.ChatConversationRepository;
import com.campusmarketplace.domain.repository.ChatMessageRepository;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final ListingRepository listingRepository;
    private final NotificationService notificationService;
    private final SecurityContextHelper securityContextHelper;

    /**
     * Send a message (creates conversation if doesn't exist)
     */
    @Transactional
    public ChatMessageResponse sendMessage(SendMessageRequest request) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        // Get or create conversation
        Listing listing = listingRepository.findByIdWithRelations(request.getListingId())
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        
        ChatConversation conversation = getOrCreateConversation(listing, currentUser);
        
        // Determine message type
        ChatMessage.MessageType messageType = ChatMessage.MessageType.TEXT;
        if (request.getMessageType() != null) {
            messageType = ChatMessage.MessageType.valueOf(request.getMessageType());
        }
        
        // Create message
        ChatMessage message = ChatMessage.builder()
                .conversation(conversation)
                .sender(currentUser)
                .message(request.getMessage())
                .messageType(messageType)
                .isRead(false)
                .build();
        
        message = messageRepository.save(message);
        
        // Update conversation
        conversation.setLastMessage(request.getMessage());
        conversation.setLastMessageSenderId(currentUser.getId());
        
        // Increment unread count for receiver
        Long receiverId = currentUser.getId().equals(conversation.getBuyer().getId()) 
                ? conversation.getSeller().getId() 
                : conversation.getBuyer().getId();
        conversation.incrementUnreadCount(receiverId);
        
        conversationRepository.save(conversation);
        
        // Create notification for receiver
        String notificationMessage = String.format("New message from %s about %s", 
                currentUser.getFullName(), listing.getTitle());
        notificationService.createNotification(
                receiverId,
                Notification.NotificationType.NEW_MESSAGE,
                "New Message",
                notificationMessage,
                conversation.getId(),
                "CONVERSATION"
        );
        
        log.info("Message sent by user {} in conversation {}", currentUser.getId(), conversation.getId());
        
        return mapToMessageResponse(message);
    }

    /**
     * Get all conversations for current user
     */
    @Transactional(readOnly = true)
    public Page<ChatConversationResponse> getConversations(int page, int size) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        Page<ChatConversation> conversations = conversationRepository.findByUserIdAndStatus(
                currentUser.getId(),
                ChatConversation.ConversationStatus.ACTIVE,
                pageable
        );
        
        return conversations.map(conv -> mapToConversationResponse(conv, currentUser.getId()));
    }

    /**
     * Get messages in a conversation
     */
    @Transactional(readOnly = true)
    public Page<ChatMessageResponse> getMessages(Long conversationId, int page, int size) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        // Verify user has access to this conversation
        ChatConversation conversation = conversationRepository.findByIdWithRelations(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!conversation.getBuyer().getId().equals(currentUser.getId()) &&
            !conversation.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied to this conversation");
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
        Page<ChatMessage> messages = messageRepository.findByConversationId(conversationId, pageable);
        
        return messages.map(this::mapToMessageResponse);
    }

    /**
     * Mark messages as read
     */
    @Transactional
    public void markMessagesAsRead(Long conversationId) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        ChatConversation conversation = conversationRepository.findByIdWithRelations(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        // Verify access
        if (!conversation.getBuyer().getId().equals(currentUser.getId()) &&
            !conversation.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        // Mark messages as read
        int updatedCount = messageRepository.markAllAsRead(conversationId, currentUser.getId());
        
        // Reset unread count for current user
        conversation.resetUnreadCount(currentUser.getId());
        conversationRepository.save(conversation);
        
        log.info("Marked {} messages as read in conversation {} for user {}", 
                updatedCount, conversationId, currentUser.getId());
    }

    /**
     * Get unread conversations count
     */
    @Transactional(readOnly = true)
    public long getUnreadConversationsCount() {
        User currentUser = securityContextHelper.getCurrentUser();
        return conversationRepository.countUnreadConversations(currentUser.getId());
    }

    /**
     * Archive a conversation
     */
    @Transactional
    public void archiveConversation(Long conversationId) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        ChatConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        // Verify access
        if (!conversation.getBuyer().getId().equals(currentUser.getId()) &&
            !conversation.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        conversation.setStatus(ChatConversation.ConversationStatus.ARCHIVED);
        conversationRepository.save(conversation);
        
        log.info("Conversation {} archived by user {}", conversationId, currentUser.getId());
    }

    /**
     * Get or create conversation
     */
    private ChatConversation getOrCreateConversation(Listing listing, User currentUser) {
        // Check if current user is seller
        boolean isSeller = listing.getSeller().getId().equals(currentUser.getId());
        
        if (isSeller) {
            // Seller trying to message - check if conversation already exists
            // Find conversation where this user is the seller
            ChatConversation existingConversation = conversationRepository
                    .findByListingIdAndSellerId(listing.getId(), currentUser.getId())
                    .orElse(null);
            
            if (existingConversation != null) {
                // Conversation exists, seller can reply
                return existingConversation;
            } else {
                // No conversation exists and seller is trying to initiate
                throw new RuntimeException("Seller cannot initiate conversation. Buyer must start.");
            }
        } else {
            // Buyer sending message - can create or use existing conversation
            User buyer = currentUser;
            User seller = listing.getSeller();
            
            return conversationRepository.findByListingIdAndBuyerId(listing.getId(), buyer.getId())
                    .orElseGet(() -> {
                        ChatConversation newConversation = ChatConversation.builder()
                                .listing(listing)
                                .buyer(buyer)
                                .seller(seller)
                                .status(ChatConversation.ConversationStatus.ACTIVE)
                                .build();
                        return conversationRepository.save(newConversation);
                    });
        }
    }

    /**
     * Map to conversation response
     */
    private ChatConversationResponse mapToConversationResponse(ChatConversation conversation, Long currentUserId) {
        return ChatConversationResponse.builder()
                .id(conversation.getId())
                .listingId(conversation.getListing().getId())
                .listingTitle(conversation.getListing().getTitle())
                .listingImage(conversation.getListing().getPrimaryImage())
                .buyerId(conversation.getBuyer().getId())
                .buyerName(conversation.getBuyer().getFullName())
                .sellerId(conversation.getSeller().getId())
                .sellerName(conversation.getSeller().getFullName())
                .lastMessage(conversation.getLastMessage())
                .lastMessageSenderId(conversation.getLastMessageSenderId())
                .unreadCount(conversation.getUnreadCountForUser(currentUserId))
                .status(conversation.getStatus().name())
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }

    /**
     * Map to message response
     */
    private ChatMessageResponse mapToMessageResponse(ChatMessage message) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversation().getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getFullName())
                .message(message.getMessage())
                .messageType(message.getMessageType().name())
                .isRead(message.getIsRead())
                .readAt(message.getReadAt())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
