package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.ChatConversationResponse;
import com.campusmarketplace.application.dto.ChatMessageResponse;
import com.campusmarketplace.application.dto.SendMessageRequest;
import com.campusmarketplace.application.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "In-app chat and negotiation endpoints")
public class ChatController {

    private final ChatService chatService;

    /**
     * Send a message (creates conversation if doesn't exist)
     */
    @PostMapping("/messages")
    @Operation(summary = "Send a message", description = "Send a message about a listing. Creates conversation if it doesn't exist.")
    public ResponseEntity<ChatMessageResponse> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        ChatMessageResponse response = chatService.sendMessage(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all conversations for current user
     */
    @GetMapping("/conversations")
    @Operation(summary = "Get conversations", description = "Get paginated list of conversations for current user")
    public ResponseEntity<Page<ChatConversationResponse>> getConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Page<ChatConversationResponse> conversations = chatService.getConversations(page, size);
        return ResponseEntity.ok(conversations);
    }

    /**
     * Get conversation details
     */
    @GetMapping("/conversations/{id}")
    @Operation(summary = "Get conversation details", description = "Get details of a specific conversation")
    public ResponseEntity<ChatConversationResponse> getConversation(@PathVariable Long id) {
        // Implementation would be similar to getMessages but return conversation metadata
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Get messages in a conversation
     */
    @GetMapping("/conversations/{id}/messages")
    @Operation(summary = "Get messages", description = "Get paginated messages in a conversation")
    public ResponseEntity<Page<ChatMessageResponse>> getMessages(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        Page<ChatMessageResponse> messages = chatService.getMessages(id, page, size);
        return ResponseEntity.ok(messages);
    }

    /**
     * Mark messages as read
     */
    @PutMapping("/conversations/{id}/read")
    @Operation(summary = "Mark as read", description = "Mark all messages in conversation as read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        chatService.markMessagesAsRead(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Archive a conversation
     */
    @PutMapping("/conversations/{id}/archive")
    @Operation(summary = "Archive conversation", description = "Archive a conversation")
    public ResponseEntity<Void> archiveConversation(@PathVariable Long id) {
        chatService.archiveConversation(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Get unread conversations count
     */
    @GetMapping("/conversations/unread-count")
    @Operation(summary = "Get unread count", description = "Get count of conversations with unread messages")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        long count = chatService.getUnreadConversationsCount();
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }
}
