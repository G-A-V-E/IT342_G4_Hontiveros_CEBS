package edu.cit.hontiveros.cebs.repository;

import edu.cit.hontiveros.cebs.model.VerificationToken;
import edu.cit.hontiveros.cebs.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing VerificationToken entities.
 * Provides methods for token lookup, validation, and cleanup.
 */
@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, UUID> {

    /**
     * Find a verification token by its token string
     * @param token the token string
     * @return an Optional containing the token if found
     */
    Optional<VerificationToken> findByToken(String token);

    /**
     * Find a verification token by user and token
     * @param user the user
     * @param token the token string
     * @return an Optional containing the token if found
     */
    Optional<VerificationToken> findByUserAndToken(User user, String token);

    /**
     * Find the latest unused token for a user
     * @param user the user
     * @return an Optional containing the token if found
     */
    Optional<VerificationToken> findFirstByUserAndUsedFalseOrderByCreatedAtDesc(User user);

    /**
     * Find all tokens for a user created after a specific date
     * @param user the user
     * @param createdAt the cutoff date
     * @return list of tokens created after the specified date
     */
    List<VerificationToken> findByUserAndCreatedAtAfter(User user, Instant createdAt);

    /**
     * Delete tokens that are expired, used, or older than the cutoff date
     * @param expiryDateBefore delete tokens with expiry date before this
     * @param used delete tokens that are used
     * @param createdAtBefore delete tokens created before this date
     * @return the number of deleted tokens
     */
    @Modifying
    @Query("DELETE FROM VerificationToken vt WHERE vt.expiryDate < :expiryDateBefore OR vt.used = :used OR vt.createdAt < :createdAtBefore")
    long deleteByExpiryDateBeforeOrUsedTrueOrCreatedAtBefore(
        @Param("expiryDateBefore") Instant expiryDateBefore,
        @Param("used") boolean used,
        @Param("createdAtBefore") Instant createdAtBefore);

    /**
     * Count tokens created today for a specific user
     * @param user the user
     * @param createdAtAfter start of today
     * @return count of tokens created today
     */
    long countByUserAndCreatedAtAfter(User user, Instant createdAtAfter);
}
