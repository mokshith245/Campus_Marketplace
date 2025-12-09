package com.campusmarketplace.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${email.from:noreply@campusmarketplace.com}")
    private String fromEmail;

    @Value("${email.from-name:Campus Marketplace}")
    private String fromName;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Async
    public void sendVerificationEmail(String toEmail, String token, String firstName) {
        try {
            String verificationLink = frontendUrl + "/verify-email?token=" + token;
            
            String subject = "Verify Your Email - Campus Marketplace";
            String body = String.format(
                "Hi %s,\n\n" +
                "Welcome to Campus Marketplace!\n\n" +
                "Please verify your email address by clicking the link below:\n" +
                "%s\n\n" +
                "This link will expire in 24 hours.\n\n" +
                "If you didn't create an account, please ignore this email.\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                firstName, verificationLink
            );

            sendEmail(toEmail, subject, body);
            log.info("Verification email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send verification email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String token, String firstName) {
        try {
            String resetLink = frontendUrl + "/reset-password?token=" + token;
            
            String subject = "Password Reset Request - Campus Marketplace";
            String body = String.format(
                "Hi %s,\n\n" +
                "We received a request to reset your password.\n\n" +
                "Click the link below to reset your password:\n" +
                "%s\n\n" +
                "This link will expire in 1 hour.\n\n" +
                "If you didn't request a password reset, please ignore this email.\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                firstName, resetLink
            );

            sendEmail(toEmail, subject, body);
            log.info("Password reset email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendWelcomeEmail(String toEmail, String firstName) {
        try {
            String subject = "Welcome to Campus Marketplace!";
            String body = String.format(
                "Hi %s,\n\n" +
                "Your email has been verified successfully!\n\n" +
                "You can now start buying and selling items on your campus marketplace.\n\n" +
                "Happy trading!\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                firstName
            );

            sendEmail(toEmail, subject, body);
            log.info("Welcome email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendAccountApprovalEmail(String toEmail, String firstName) {
        try {
            String subject = "Your Account Has Been Approved!";
            String body = String.format(
                "Hi %s,\n\n" +
                "Great news! Your account has been approved by the admin.\n\n" +
                "You can now access all features of Campus Marketplace.\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                firstName
            );

            sendEmail(toEmail, subject, body);
            log.info("Account approval email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send account approval email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendAccountSuspensionEmail(String toEmail, String firstName, String reason) {
        try {
            String subject = "Your Account Has Been Suspended";
            String body = String.format(
                "Hi %s,\n\n" +
                "Your account has been suspended.\n\n" +
                "Reason: %s\n\n" +
                "If you believe this is a mistake, please contact support.\n\n" +
                "Best regards,\n" +
                "Campus Marketplace Team",
                firstName, reason != null ? reason : "Violation of terms of service"
            );

            sendEmail(toEmail, subject, body);
            log.info("Account suspension email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send account suspension email to {}: {}", toEmail, e.getMessage());
        }
    }

    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
