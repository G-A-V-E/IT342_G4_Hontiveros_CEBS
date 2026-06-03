package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.model.User;

public interface EmailService {
    
    /**
     * Send email verification to a user
     * @param user the user to verify
     * @param verificationToken the verification token
     */
    void sendEmailVerification(User user, String verificationToken);
    
    /**
     * Send email notification when a borrow request is approved
     * @param borrowRequest the approved borrow request
     */
    void sendApprovalNotification(BorrowRequest borrowRequest);
    
    /**
     * Send email notification when a borrow request is rejected
     * @param borrowRequest the rejected borrow request
     */
    void sendRejectionNotification(BorrowRequest borrowRequest);
    
    /**
     * Send email reminder about an approved borrow request
     * @param borrowRequest the approved borrow request
     */
    void sendBorrowReminder(BorrowRequest borrowRequest);
    
    /**
     * Send email notification when an item is returned
     * @param borrowRequest the returned borrow request
     */
    void sendReturnConfirmation(BorrowRequest borrowRequest);
}
