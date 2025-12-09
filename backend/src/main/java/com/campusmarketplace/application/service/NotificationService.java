package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.NotificationResponse;
import com.campusmarketplace.domain.entity.Notification;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.repository.NotificationRepository;
import com.campusmarketplace.domain.repository.UserRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for managing in-app notifications and email notifications
 * Used for marketplace events like new messages, orders, etc.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SecurityContextHelper securityContextHelper;

    @Value("${email.from:noreply@campusmarketplace.com}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    // ==================== In-App Notification Methods ====================

    /**
     * Create an in-app notification (internal use by other services)
     */
    @Async
    @Transactional
    public void createNotification(
            Long userId,
            Notification.NotificationType type,
            String title,
            String message,
            Long referenceId,
            String referenceType
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
        
        log.info("In-app notification created for user {} - type: {}", userId, type);
    }

    /**
     * Get all notifications for current user
     */
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(int page, int size) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Notification> notifications = notificationRepository.findByUserId(currentUser.getId(), pageable);
        
        return notifications.map(this::mapToResponse);
    }

    /**
     * Get unread notifications
     */
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUnreadNotifications(int page, int size) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Notification> notifications = notificationRepository.findUnreadByUserId(currentUser.getId(), pageable);
        
        return notifications.map(this::mapToResponse);
    }

    /**
     * Get unread count
     */
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        User currentUser = securityContextHelper.getCurrentUser();
        return notificationRepository.countUnreadByUserId(currentUser.getId());
    }

    /**
     * Mark single notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        // Verify ownership
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        notification.markAsRead();
        notificationRepository.save(notification);
        
        log.info("Notification {} marked as read by user {}", notificationId, currentUser.getId());
    }

    /**
     * Mark all notifications as read
     */
    @Transactional
    public void markAllAsRead() {
        User currentUser = securityContextHelper.getCurrentUser();
        
        int updatedCount = notificationRepository.markAllAsRead(currentUser.getId());
        
        log.info("Marked {} notifications as read for user {}", updatedCount, currentUser.getId());
    }

    /**
     * Delete a notification
     */
    @Transactional
    public void deleteNotification(Long notificationId) {
        User currentUser = securityContextHelper.getCurrentUser();
        
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        // Verify ownership
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        notificationRepository.delete(notification);
        
        log.info("Notification {} deleted by user {}", notificationId, currentUser.getId());
    }

    /**
     * Cleanup old read notifications (admin use)
     */
    @Transactional
    public int cleanupOldNotifications(int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        int deletedCount = notificationRepository.deleteOlderThan(cutoffDate);
        
        log.info("Cleaned up {} old notifications older than {} days", deletedCount, daysOld);
        return deletedCount;
    }

    /**
     * Map to response DTO
     */
    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType().name())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .referenceId(notification.getReferenceId())
                .referenceType(notification.getReferenceType())
                .isRead(notification.getIsRead())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    // ==================== Email Notification Methods (Existing) ====================

    /**
     * Send notification to seller when someone is interested in their item
     */
    @Async
    public void sendNewInterestNotification(String sellerEmail, String sellerName, 
                                           String itemName, String buyerName) {
        try {
            String subject = "New Interest in Your Item - " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "%s is interested in your item: %s\n\n" +
                "Log in to view details and respond:\n" +
                "%s/dashboard/items\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                sellerName, buyerName, itemName, frontendUrl
            );

            sendEmail(sellerEmail, subject, body);
            log.info("Interest notification sent to seller: {}", sellerEmail);
        } catch (Exception e) {
            log.error("Failed to send interest notification: {}", e.getMessage());
        }
    }

    /**
     * Send notification when item is sold
     */
    @Async
    public void sendItemSoldNotification(String sellerEmail, String sellerName, 
                                        String itemName, String buyerName) {
        try {
            String subject = "Your Item Has Been Sold! - " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "Congratulations! Your item '%s' has been sold to %s.\n\n" +
                "Please coordinate with the buyer for pickup/delivery.\n\n" +
                "View transaction details:\n" +
                "%s/dashboard/sales\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                sellerName, itemName, buyerName, frontendUrl
            );

            sendEmail(sellerEmail, subject, body);
            log.info("Item sold notification sent to: {}", sellerEmail);
        } catch (Exception e) {
            log.error("Failed to send item sold notification: {}", e.getMessage());
        }
    }

    /**
     * Send notification when item is purchased
     */
    @Async
    public void sendPurchaseConfirmation(String buyerEmail, String buyerName, 
                                        String itemName, String sellerName) {
        try {
            String subject = "Purchase Confirmation - " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "Thank you for your purchase!\n\n" +
                "Item: %s\n" +
                "Seller: %s\n\n" +
                "Please coordinate with the seller for pickup/delivery.\n\n" +
                "View your order:\n" +
                "%s/dashboard/orders\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                buyerName, itemName, sellerName, frontendUrl
            );

            sendEmail(buyerEmail, subject, body);
            log.info("Purchase confirmation sent to: {}", buyerEmail);
        } catch (Exception e) {
            log.error("Failed to send purchase confirmation: {}", e.getMessage());
        }
    }

    /**
     * Send notification when seller receives a message
     */
    @Async
    public void sendNewMessageNotification(String recipientEmail, String recipientName, 
                                          String senderName, String itemName) {
        try {
            String subject = "New Message About: " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "You have a new message from %s regarding your item: %s\n\n" +
                "Log in to view and respond:\n" +
                "%s/messages\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                recipientName, senderName, itemName, frontendUrl
            );

            sendEmail(recipientEmail, subject, body);
            log.info("New message notification sent to: {}", recipientEmail);
        } catch (Exception e) {
            log.error("Failed to send message notification: {}", e.getMessage());
        }
    }

    /**
     * Send notification when item price is reduced
     */
    @Async
    public void sendPriceDropNotification(String buyerEmail, String buyerName, 
                                         String itemName, double oldPrice, double newPrice) {
        try {
            String subject = "Price Drop Alert - " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "Good news! The price of an item you're watching has dropped.\n\n" +
                "Item: %s\n" +
                "Old Price: $%.2f\n" +
                "New Price: $%.2f\n" +
                "You Save: $%.2f (%.0f%% off)\n\n" +
                "View item:\n" +
                "%s/items\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                buyerName, itemName, oldPrice, newPrice, 
                (oldPrice - newPrice), ((oldPrice - newPrice) / oldPrice * 100),
                frontendUrl
            );

            sendEmail(buyerEmail, subject, body);
            log.info("Price drop notification sent to: {}", buyerEmail);
        } catch (Exception e) {
            log.error("Failed to send price drop notification: {}", e.getMessage());
        }
    }

    /**
     * Send notification when item is back in stock / re-listed
     */
    @Async
    public void sendItemAvailableNotification(String buyerEmail, String buyerName, 
                                             String itemName, String sellerName) {
        try {
            String subject = "Item Available Again - " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "Great news! An item you were interested in is available again.\n\n" +
                "Item: %s\n" +
                "Seller: %s\n\n" +
                "View item:\n" +
                "%s/items\n\n" +
                "Hurry, it might not last long!\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                buyerName, itemName, sellerName, frontendUrl
            );

            sendEmail(buyerEmail, subject, body);
            log.info("Item available notification sent to: {}", buyerEmail);
        } catch (Exception e) {
            log.error("Failed to send item available notification: {}", e.getMessage());
        }
    }

    /**
     * Send notification for order status updates
     */
    @Async
    public void sendOrderStatusUpdate(String userEmail, String userName, 
                                     String itemName, String status) {
        try {
            String subject = "Order Status Update - " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "Your order status has been updated.\n\n" +
                "Item: %s\n" +
                "Status: %s\n\n" +
                "View order details:\n" +
                "%s/dashboard/orders\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                userName, itemName, status, frontendUrl
            );

            sendEmail(userEmail, subject, body);
            log.info("Order status notification sent to: {}", userEmail);
        } catch (Exception e) {
            log.error("Failed to send order status notification: {}", e.getMessage());
        }
    }

    /**
     * Send notification when item listing expires
     */
    @Async
    public void sendListingExpiryNotification(String sellerEmail, String sellerName, 
                                             String itemName, int daysUntilExpiry) {
        try {
            String subject = "Your Listing is Expiring Soon - " + itemName;
            String body = String.format(
                "Hi %s,\n\n" +
                "Your item listing '%s' will expire in %d day(s).\n\n" +
                "To keep your listing active, please log in and renew it:\n" +
                "%s/dashboard/items\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                sellerName, itemName, daysUntilExpiry, frontendUrl
            );

            sendEmail(sellerEmail, subject, body);
            log.info("Listing expiry notification sent to: {}", sellerEmail);
        } catch (Exception e) {
            log.error("Failed to send listing expiry notification: {}", e.getMessage());
        }
    }

    /**
     * Send generic notification
     */
    @Async
    public void sendNotification(String toEmail, String subject, String message) {
        try {
            sendEmail(toEmail, subject, message);
            log.info("Custom notification sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send custom notification: {}", e.getMessage());
        }
    }

    /**
     * Helper method to send email
     */
    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
