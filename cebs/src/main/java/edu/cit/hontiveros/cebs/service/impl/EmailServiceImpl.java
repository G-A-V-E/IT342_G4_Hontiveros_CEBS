package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Implementation of EmailService.
 * Handles all email communications including verification, notifications, and reminders.
 * All email sending is done asynchronously to avoid blocking the main application flow.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.name:Campus Equipment Borrowing System}")
    private String appName;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Value("${app.verification.expiry-hours:24}")
    private int verificationExpiryHours;

    /**
     * The email address to use as the sender
     */
    @Value("${spring.mail.username:noreply@cebs.edu}")
    private String fromEmail;

    @Override
    @Async
    public void sendEmailVerification(User user, String verificationToken) {
        String to = user.getEmail();
        String subject = String.format("[%s] Verify Your Email Address", appName);
        
        String verificationLink = String.format("%s/verify-email?token=%s", 
            frontendUrl, verificationToken);
        
        String userName = formatUserName(user);
        
        String content = buildEmailHtml(
            "Verify Your Email Address",
            String.format("Hello %s,", userName),
            "Thank you for registering with " + appName + ". Please verify your email address by clicking the button below.",
            buildVerificationButtonHtml(verificationLink),
            "If you did not create an account, please ignore this email. Your account will remain inactive until verification.",
            "Welcome to " + appName + "!"
        );

        sendEmail(to, subject, content);
        log.info("Verification email sent to {}", to);
    }

    /**
     * Build HTML for the verification button and link
     */
    private String buildVerificationButtonHtml(String verificationLink) {
        return String.format("""
            <div style="margin: 20px 0; padding: 15px; background-color: #f8f9fa; border-radius: 5px; text-align: center;">
                <a href="%s" style="display: inline-block; padding: 12px 30px; background-color: #007bff; color: white; text-decoration: none; border-radius: 5px; font-weight: bold;">Verify Email Address</a>
                <p style="margin-top: 15px; font-size: 12px; color: #666;">Or copy and paste this link into your browser:</p>
                <p style="word-break: break-all; color: #007bff;">%s</p>
            </div>
            <p style="font-size: 12px; color: #666;">This link will expire in %d hours.</p>
            """,
            verificationLink, verificationLink, verificationExpiryHours);
    }

    /**
     * Format user name for display
     */
    private String formatUserName(User user) {
        String firstName = user.getFirstName() != null ? user.getFirstName().trim() : "";
        String lastName = user.getLastName() != null ? user.getLastName().trim() : "";
        
        if (!firstName.isEmpty() && !lastName.isEmpty()) {
            return firstName + " " + lastName;
        } else if (!firstName.isEmpty()) {
            return firstName;
        } else if (!lastName.isEmpty()) {
            return lastName;
        } else {
            return "User";
        }
    }

    @Override
    @Async
    public void sendApprovalNotification(BorrowRequest borrowRequest) {
        User user = borrowRequest.getUser();
        String to = user.getEmail();
        String subject = String.format("[%s] Borrow Request Approved - %s", appName, borrowRequest.getEquipment().getName());
        
        String content = buildEmailHtml(
            "Borrow Request Approved!",
            String.format("Hello %s,", formatUserName(user)),
            String.format("Good news! Your borrow request for <strong>%s</strong> has been <span style='color: green; font-weight: bold;'>APPROVED</span>.", 
                borrowRequest.getEquipment().getName()),
            String.format("""
                <div style="margin: 20px 0; padding: 15px; background-color: #f8f9fa; border-radius: 5px;">
                    <p><strong>Equipment:</strong> %s</p>
                    <p><strong>Request Date:</strong> %s</p>
                    <p><strong>Expected Return Date:</strong> %s</p>
                    <p><strong>Purpose:</strong> %s</p>
                </div>
                """,
                borrowRequest.getEquipment().getName(),
                borrowRequest.getRequestDate(),
                borrowRequest.getReturnDate(),
                borrowRequest.getPurpose()),
            "You can now pick up your equipment from the lending desk. Please remember to return it by the expected return date.",
            "Thank you for using our service!"
        );

        sendEmail(to, subject, content);
        log.info("Sent approval notification email to {} for borrow request #{}", to, borrowRequest.getId());
    }

    @Override
    @Async
    public void sendRejectionNotification(BorrowRequest borrowRequest) {
        User user = borrowRequest.getUser();
        String to = user.getEmail();
        String subject = String.format("[%s] Borrow Request Update - %s", appName, borrowRequest.getEquipment().getName());
        
        String content = buildEmailHtml(
            "Borrow Request Update",
            String.format("Hello %s,", formatUserName(user)),
            String.format("We regret to inform you that your borrow request for <strong>%s</strong> has been <span style='color: red; font-weight: bold;'>REJECTED</span>.", 
                borrowRequest.getEquipment().getName()),
            String.format("""
                <div style="margin: 20px 0; padding: 15px; background-color: #f8f9fa; border-radius: 5px;">
                    <p><strong>Equipment:</strong> %s</p>
                    <p><strong>Requested Date:</strong> %s</p>
                    <p><strong>Purpose:</strong> %s</p>
                </div>
                """,
                borrowRequest.getEquipment().getName(),
                borrowRequest.getRequestDate(),
                borrowRequest.getPurpose()),
            "If you have any questions about this decision, please contact the equipment lending desk for more information.",
            "We apologize for any inconvenience."
        );

        sendEmail(to, subject, content);
        log.info("Sent rejection notification email to {} for borrow request #{}", to, borrowRequest.getId());
    }

    @Override
    @Async
    public void sendBorrowReminder(BorrowRequest borrowRequest) {
        User user = borrowRequest.getUser();
        String to = user.getEmail();
        String subject = String.format("[%s] Reminder: Return %s by %s", appName, borrowRequest.getEquipment().getName(), borrowRequest.getReturnDate());
        
        String content = buildEmailHtml(
            "Equipment Return Reminder",
            String.format("Hello %s,", formatUserName(user)),
            "This is a friendly reminder that you currently have borrowed equipment that needs to be returned.",
            String.format("""
                <div style="margin: 20px 0; padding: 15px; background-color: #fff3cd; border: 1px solid #ffc107; border-radius: 5px;">
                    <p><strong>Equipment:</strong> %s</p>
                    <p><strong>Expected Return Date:</strong> %s</p>
                    <p><strong>Purpose:</strong> %s</p>
                </div>
                """,
                borrowRequest.getEquipment().getName(),
                borrowRequest.getReturnDate(),
                borrowRequest.getPurpose()),
            "Please return the equipment to the lending desk by the expected return date to avoid any late fees or penalties. If you need to extend your borrowing period, please contact us.",
            "Thank you for your cooperation!"
        );

        sendEmail(to, subject, content);
        log.info("Sent borrow reminder email to {} for borrow request #{}", to, borrowRequest.getId());
    }

    @Override
    @Async
    public void sendReturnConfirmation(BorrowRequest borrowRequest) {
        User user = borrowRequest.getUser();
        String to = user.getEmail();
        String subject = String.format("[%s] Item Returned - %s", appName, borrowRequest.getEquipment().getName());
        
        String content = buildEmailHtml(
            "Item Successfully Returned",
            String.format("Hello %s,", formatUserName(user)),
            String.format("Thank you! Your borrowed item <strong>%s</strong> has been successfully returned.", 
                borrowRequest.getEquipment().getName()),
            String.format("""
                <div style="margin: 20px 0; padding: 15px; background-color: #d4edda; border: 1px solid #c3e6cb; border-radius: 5px;">
                    <p><strong>Equipment:</strong> %s</p>
                    <p><strong>Return Date:</strong> %s</p>
                    <p><strong>Status:</strong> <span style='color: green; font-weight: bold;'>RETURNED</span></p>
                </div>
                """,
                borrowRequest.getEquipment().getName(),
                borrowRequest.getReturnDate()),
            "Your borrowing record has been updated. We hope to serve you again soon!",
            "Thank you for using our service!"
        );

        sendEmail(to, subject, content);
        log.info("Sent return confirmation email to {} for borrow request #{}", to, borrowRequest.getId());
    }

    private String buildEmailHtml(String title, String greeting, String mainMessage, String detailsHtml, String instructions, String closing) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        max-width: 600px;
                        margin: 0 auto;
                        padding: 20px;
                    }
                    .header {
                        background-color: #007bff;
                        color: white;
                        padding: 20px;
                        text-align: center;
                        border-radius: 5px 5px 0 0;
                    }
                    .content {
                        background-color: #ffffff;
                        padding: 30px;
                        border: 1px solid #ddd;
                        border-top: none;
                    }
                    .footer {
                        background-color: #f8f9fa;
                        padding: 15px;
                        text-align: center;
                        font-size: 12px;
                        color: #666;
                        border: 1px solid #ddd;
                        border-top: none;
                        border-radius: 0 0 5px 5px;
                    }
                    h2 {
                        margin-top: 0;
                        color: #007bff;
                    }
                </style>
            </head>
            <body>
                <div class="header">
                    <h2>%s</h2>
                </div>
                <div class="content">
                    <p>%s</p>
                    <p>%s</p>
                    %s
                    <p>%s</p>
                    <p><em>%s</em></p>
                </div>
                <div class="footer">
                    <p>&copy; %s. All rights reserved.</p>
                    <p>This is an automated message. Please do not reply directly to this email.</p>
                </div>
            </body>
            </html>
            """, 
            title, greeting, mainMessage, detailsHtml, instructions, closing, appName);
    }

    /**
     * Send an email with the given parameters.
     * Uses the configured from email address.
     * 
     * @param to recipient email address
     * @param subject email subject
     * @param content email content (HTML)
     */
    private void sendEmail(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            
            mailSender.send(message);
            log.debug("Email sent successfully to {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            // Don't throw exception to avoid disrupting the main flow
            // The caller should handle this gracefully
        }
    }
}