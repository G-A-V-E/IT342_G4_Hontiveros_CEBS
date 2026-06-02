package edu.cit.hontiveros.cebs.config;

import edu.cit.hontiveros.cebs.model.Category;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.CategoryRepository;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * DataInitializer creates a default admin account on application startup.
 * 
 * ADMIN ACCOUNT CREDENTIALS:
 * - Email: admin@cebs.com
 * - Password: Admin123!
 * 
 * IMPORTANT: Change these credentials in production!
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Seed default categories
        seedCategories();
        
        // Create default admin account if it doesn't exist
        createAdminAccount();
    }
    
    private void seedCategories() {
        // Define default categories
        String[][] defaultCategories = {
            {"Audio Visual", "Audio and visual equipment for presentations and events"},
            {"Computers", "Desktop computers, laptops, and related accessories"},
            {"Networking", "Network equipment including routers, switches, and cables"},
            {"Peripherals", "Keyboards, mice, monitors, and other peripheral devices"},
            {"Tools", "Hardware tools and testing equipment"}
        };
        
        for (String[] catData : defaultCategories) {
            if (!categoryRepository.existsByName(catData[0])) {
                Category category = new Category();
                category.setName(catData[0]);
                category.setDescription(catData[1]);
                categoryRepository.save(category);
                log.info("Created category: {}", catData[0]);
            }
        }
    }
    
    private void createAdminAccount() {
        String adminEmail = "admin@cebs.com";
        
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setRole("admin");
            
            userRepository.save(admin);
            log.info("========================================");
            log.info("DEFAULT ADMIN ACCOUNT CREATED");
            log.info("Email: {}", adminEmail);
            log.info("Password: Admin123!");
            log.info("Please change these credentials in production!");
            log.info("========================================");
        } else {
            log.info("Admin account already exists, skipping creation.");
        }
    }
}