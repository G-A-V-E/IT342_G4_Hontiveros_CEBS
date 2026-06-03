package edu.cit.hontiveros.cebs.config;

import edu.cit.hontiveros.cebs.service.VerificationTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Scheduled tasks for system maintenance.
 * Handles periodic cleanup of expired verification tokens and other maintenance tasks.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasks {

    private final VerificationTokenService verificationTokenService;

    /**
     * Daily cleanup of expired and used verification tokens.
     * Runs every day at 2:00 AM.
     * Deletes tokens that are:
     * - Expired (expiry date has passed)
     * - Used (already used for verification)
     * - Older than 7 days
     */
    @Scheduled(cron = "0 0 2 * * *") // Every day at 2:00 AM
    public void cleanupExpiredVerificationTokens() {
        log.info("Starting scheduled cleanup of expired verification tokens");
        
        try {
            // Delete tokens older than 7 days
            Instant cutoffDate = Instant.now().minus(7, ChronoUnit.DAYS);
            long deletedCount = verificationTokenService.deleteExpiredTokens(cutoffDate);
            log.info("Cleanup completed. Deleted {} verification tokens", deletedCount);
        } catch (Exception e) {
            log.error("Error during verification token cleanup: {}", e.getMessage(), e);
        }
    }

    /**
     * Hourly health check task.
     * Runs every hour to log system health.
     */
    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void hourlyHealthCheck() {
        log.debug("System health check - verification system operational");
    }
}