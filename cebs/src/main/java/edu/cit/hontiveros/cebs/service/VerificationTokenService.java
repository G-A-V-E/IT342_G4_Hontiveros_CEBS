package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.model.VerificationToken;

import java.util.Optional;

/**
 * Service interface for managing email verification tokens.
 * Handles token creation, validation, and rate limiting.
 */
public interface VerificationTokenService {

    /**
     * Create a new verification token for a user.
     * Invalidates any existing unused tokens for the same user.
     * @param user the user to create the token for
     * @return the created verification token
     */
    VerificationToken createVerificationToken(User user);

    /**
     * Validate a verification token.
     * Checks if token exists, is not used, and is not expired.
     * @param token the token to validate
     * @return an Optional containing the token if valid
     */
    Optional<VerificationToken> validateToken(String token);

    /**
     * Mark a token as used after successful verification.
     * @param token the token to mark as used
     */
    void markTokenAsUsed(VerificationToken token);

    /**
     * Get the latest unused token for a user.
     * @param user the user
     * @return an Optional containing the token if found
     */
    Optional<VerificationToken> getLatestUnusedToken(User user);

    /**
     * Check if a user can resend verification email based on rate limits.
     * @param user the user
     * @param cooldownSeconds minimum seconds between resends
     * @param maxResendsPerDay maximum resends allowed per day
     * @return true if the user can resend
     */
    boolean canResendVerification(User user, int cooldownSeconds, int maxResendsPerDay);

    /**
     * Get the number of verification emails sent today for a user.
     * @param user the user
     * @return the count of resends today
     */
    int getTodayResendCount(User user);

    /**
     * Delete all expired or used tokens older than the specified date.
     * @param cutoffDate tokens older than this date will be deleted
     * @return the number of tokens deleted
     */
    long deleteExpiredTokens(java.time.Instant cutoffDate);
}
