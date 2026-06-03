package edu.cit.hontiveros.cebs.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing an email verification token.
 * Used for verifying user email addresses during registration.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "verification_tokens")
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private Instant expiryDate;

    @Column(nullable = false)
    private boolean used = false;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = true)
    private Instant lastResentAt;

    @Column(nullable = false)
    private int resendCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Check if the token is expired
     * @return true if the token is expired
     */
    public boolean isExpired() {
        return Instant.now().isAfter(expiryDate);
    }

    /**
     * Check if the token can be resent based on cooldown period
     * @param cooldownSeconds minimum seconds between resends
     * @return true if enough time has passed since last resend
     */
    public boolean canResend(int cooldownSeconds) {
        if (lastResentAt == null) {
            return true;
        }
        Instant nextAllowedResend = lastResentAt.plusSeconds(cooldownSeconds);
        return Instant.now().isAfter(nextAllowedResend);
    }

    /**
     * Mark this token as resent
     */
    public void markAsResent() {
        this.lastResentAt = Instant.now();
        this.resendCount++;
    }

    /**
     * Create a new verification token for a user
     * @param user the user to create the token for
     * @param token the token string
     * @param expiryHours hours until expiration
     * @return the created verification token
     */
    public static VerificationToken create(User user, String token, int expiryHours) {
        VerificationToken vt = new VerificationToken();
        vt.setUser(user);
        vt.setToken(token);
        vt.setExpiryDate(Instant.now().plusSeconds(expiryHours * 3600L));
        vt.setCreatedAt(Instant.now());
        vt.setUsed(false);
        vt.setResendCount(0);
        vt.setLastResentAt(null);
        return vt;
    }
}
