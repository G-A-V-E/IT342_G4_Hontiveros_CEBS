package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.exception.BadRequestException;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.model.VerificationToken;
import edu.cit.hontiveros.cebs.repository.VerificationTokenRepository;
import edu.cit.hontiveros.cebs.service.VerificationTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of VerificationTokenService.
 * Handles token creation, validation, rate limiting, and cleanup.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationTokenServiceImpl implements VerificationTokenService {

    private final VerificationTokenRepository tokenRepository;

    @Value("${app.verification.token-length:32}")
    private int tokenLength;

    @Value("${app.verification.expiry-hours:24}")
    private int expiryHours;

    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final ZoneId DEFAULT_TIMEZONE = ZoneId.systemDefault();

    @Override
    @Transactional
    public VerificationToken createVerificationToken(User user) {
        log.debug("Creating verification token for user: {}", user.getEmail());
        
        // Invalidate any existing unused tokens for this user
        Optional<VerificationToken> existingToken = tokenRepository
            .findFirstByUserAndUsedFalseOrderByCreatedAtDesc(user);
        if (existingToken.isPresent()) {
            VerificationToken token = existingToken.get();
            token.setUsed(true);
            tokenRepository.save(token);
            log.debug("Invalidated existing unused token for user: {}", user.getEmail());
        }

        // Generate a new secure random token
        String tokenString = generateSecureToken();
        VerificationToken token = VerificationToken.create(user, tokenString, expiryHours);
        VerificationToken savedToken = tokenRepository.save(token);
        log.info("Created verification token for user: {}", user.getEmail());
        return savedToken;
    }

    @Override
    public Optional<VerificationToken> validateToken(String token) {
        log.debug("Validating verification token");
        
        Optional<VerificationToken> verificationToken = tokenRepository.findByToken(token);
        
        if (verificationToken.isEmpty()) {
            log.warn("Verification token not found");
            return Optional.empty();
        }

        VerificationToken vt = verificationToken.get();
        
        // Check if user still exists
        if (vt.getUser() == null) {
            log.warn("Token found but associated user is null");
            throw new BadRequestException("Invalid token - user not found");
        }

        // Check if token is already used
        if (vt.isUsed()) {
            log.warn("Verification token has already been used");
            throw new BadRequestException("Token has already been used");
        }

        // Check if token is expired
        if (vt.isExpired()) {
            log.warn("Verification token has expired");
            throw new BadRequestException("Token has expired");
        }

        log.info("Verification token validated successfully for user: {}", vt.getUser().getEmail());
        return verificationToken;
    }

    @Override
    @Transactional
    public void markTokenAsUsed(VerificationToken token) {
        log.debug("Marking verification token as used");
        token.setUsed(true);
        tokenRepository.save(token);
        log.info("Verification token marked as used for user: {}", token.getUser().getEmail());
    }

    @Override
    public Optional<VerificationToken> getLatestUnusedToken(User user) {
        return tokenRepository.findFirstByUserAndUsedFalseOrderByCreatedAtDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canResendVerification(User user, int cooldownSeconds, int maxResendsPerDay) {
        log.debug("Checking if user can resend verification: {}", user.getEmail());
        
        Optional<VerificationToken> latestToken = getLatestUnusedToken(user);
        
        if (latestToken.isEmpty()) {
            // No existing token, user can request one
            return true;
        }

        VerificationToken token = latestToken.get();

        // Check cooldown period
        if (!token.canResend(cooldownSeconds)) {
            log.warn("Resend cooldown not met for user: {}", user.getEmail());
            return false;
        }

        // Check daily limit
        int todayCount = getTodayResendCount(user);
        if (todayCount >= maxResendsPerDay) {
            log.warn("Daily resend limit reached for user: {}", user.getEmail());
            return false;
        }

        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public int getTodayResendCount(User user) {
        LocalDate today = LocalDate.now(DEFAULT_TIMEZONE);
        Instant startOfDay = today.atStartOfDay(DEFAULT_TIMEZONE).toInstant();
        
        List<VerificationToken> todayTokens = tokenRepository
            .findByUserAndCreatedAtAfter(user, startOfDay);
        
        int totalResends = todayTokens.stream()
            .mapToInt(VerificationToken::getResendCount)
            .sum();
        
        return totalResends;
    }

    @Override
    @Transactional
    public long deleteExpiredTokens(Instant cutoffDate) {
        log.info("Cleaning up expired verification tokens older than {}", cutoffDate);
        
        // Delete tokens that are either:
        // 1. Expired (expiryDate < now)
        // 2. Used (used = true)
        // 3. Created before cutoff date
        long deletedCount = tokenRepository.deleteByExpiryDateBeforeOrUsedTrueOrCreatedAtBefore(
            Instant.now(), true, cutoffDate);
        
        log.info("Deleted {} expired/used verification tokens", deletedCount);
        return deletedCount;
    }

    /**
     * Generate a secure random token using SecureRandom
     * @return the generated token string
     */
    private String generateSecureToken() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(tokenLength);
        for (int i = 0; i < tokenLength; i++) {
            int index = random.nextInt(ALPHANUMERIC.length());
            sb.append(ALPHANUMERIC.charAt(index));
        }
        return sb.toString();
    }
}
