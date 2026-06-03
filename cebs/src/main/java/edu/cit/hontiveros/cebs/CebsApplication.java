package edu.cit.hontiveros.cebs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application entry point for the Campus Equipment Borrowing System (CEBS).
 * 
 * Features:
 * - @EnableAsync: Enables asynchronous method execution for email sending
 * - @EnableScheduling: Enables scheduled tasks for maintenance operations
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class CebsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CebsApplication.class, args);
    }
}
