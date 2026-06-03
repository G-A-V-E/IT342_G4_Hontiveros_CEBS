package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.config.JwtUtils;
import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.RegisterRequest;
import edu.cit.hontiveros.cebs.exception.BadRequestException;
import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.model.VerificationToken;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import edu.cit.hontiveros.cebs.service.EmailService;
import edu.cit.hontiveros.cebs.service.UserService;
import edu.cit.hontiveros.cebs.service.VerificationTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Implementation of UserService.
 * Handles user registration, authentication, and email verification.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final VerificationTokenService verificationTokenService;
    private final EmailService emailService;

    @Value("${app.security.resend-cooldown-seconds:60}")
    private int resendCooldownSeconds;

    @Value("${app.security.max-resend-per-day:5}")
    private int maxResendsPerDay;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Processing registration for email: {}", request.getEmail());
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed - email already registered: {}", request.getEmail());
            throw new BadRequestException("Email already registered. Please use a different email or try logging in.");
        }

        // Validate password before processing
        validatePassword(request.getPassword());

        // Create new user
        User user = new User();
        user.setEmail(request.getEmail().toLowerCase().trim());
        
        // Encode password and validate the encoded result
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        if (encodedPassword == null || encodedPassword.trim().isEmpty()) {
            log.error("Password encoding failed for user: {}", request.getEmail());
            throw new BadRequestException("Password encoding failed. Please try again.");
        }
        user.setPassword(encodedPassword);
        
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setRole("user");
        user.setEmailVerified(false);

        user = userRepository.save(user);
        log.info("User registered successfully: {}", user.getEmail());

        // Create and send verification token
        try {
            VerificationToken verificationToken = verificationTokenService.createVerificationToken(user);
            emailService.sendEmailVerification(user, verificationToken.getToken());
            log.info("Verification email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send verification email to {}: {}", user.getEmail(), e.getMessage());
            // Don't fail registration - user can request a new verification email later
        }

        String token = jwtUtils.generateToken(user.getEmail());
        log.info("Registration completed for user: {}", user.getEmail());
        return buildAuthResponse(user, token);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        log.debug("Login attempt for email: {}", request.getEmail());
        
        // Validate password before attempting to match
        validatePassword(request.getPassword());
        
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        // Ensure stored password is not null before matching
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            log.warn("Login failed - null password for user: {}", request.getEmail());
            throw new BadRequestException("Invalid email or password");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Login failed - invalid password for user: {}", request.getEmail());
            throw new BadRequestException("Invalid email or password");
        }

        log.info("Login successful for user: {}", user.getEmail());
        String token = jwtUtils.generateToken(user.getEmail());
        return buildAuthResponse(user, token);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional
    public User updateRole(UUID userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!List.of("user", "admin").contains(role.toLowerCase())) {
            throw new BadRequestException("Invalid role value. Must be 'user' or 'admin'");
        }

        user.setRole(role.toLowerCase());
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User verifyEmail(String token) {
        log.info("Processing email verification");
        
        VerificationToken verificationToken = verificationTokenService.validateToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid or expired verification token. Please request a new one."));

        User user = verificationToken.getUser();
        
        if (user == null) {
            log.error("Verification token has no associated user");
            throw new BadRequestException("Invalid token - user not found");
        }
        
        if (user.isEmailVerified()) {
            log.info("Email already verified for user: {}", user.getEmail());
            throw new BadRequestException("Email already verified. You can now log in.");
        }

        user.setEmailVerified(true);
        userRepository.save(user);
        verificationTokenService.markTokenAsUsed(verificationToken);

        log.info("Email verified successfully for user: {}", user.getEmail());
        return user;
    }

    @Override
    @Transactional
    public void resendVerificationEmail(String email) {
        log.info("Resend verification request for email: {}", email);
        
        String normalizedEmail = email.toLowerCase().trim();
        
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("User not found with email: " + email));

        if (user.isEmailVerified()) {
            log.warn("Attempted to resend verification to already verified email: {}", email);
            throw new BadRequestException("Email already verified. You can log in to your account.");
        }

        // Check rate limiting
        boolean canResend = verificationTokenService.canResendVerification(
            user, resendCooldownSeconds, maxResendsPerDay);
        
        if (!canResend) {
            // Check if it's a cooldown issue
            var existingToken = verificationTokenService.getLatestUnusedToken(user);
            if (existingToken.isPresent() && !existingToken.get().canResend(resendCooldownSeconds)) {
                long waitTime = resendCooldownSeconds - 
                    java.time.Duration.between(
                        existingToken.get().getLastResentAt(), 
                        java.time.Instant.now()
                    ).getSeconds();
                throw new BadRequestException(
                    String.format("Please wait %d seconds before requesting another verification email", 
                    Math.max(0, waitTime)));
            }
            
            // Must be daily limit
            throw new BadRequestException(
                String.format("Daily verification email limit reached (%d emails). Please try again tomorrow.", 
                maxResendsPerDay));
        }

        // Create new verification token and send email
        VerificationToken verificationToken = verificationTokenService.createVerificationToken(user);
        verificationToken.markAsResent();
        verificationTokenService.markTokenAsUsed(verificationToken); // Mark old token as used
        
        // Create a fresh token for this resend
        VerificationToken newToken = verificationTokenService.createVerificationToken(user);
        emailService.sendEmailVerification(user, newToken.getToken());
        
        log.info("Verification email resent to: {}", user.getEmail());
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        AuthResponse.UserDTO dto = new AuthResponse.UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setRole(user.getRole());
        dto.setEmailVerified(user.isEmailVerified());
        return new AuthResponse(token, dto);
    }

    /**
     * Validates that the password meets security requirements:
     * - At least 8 characters long
     * - Contains at least one letter
     * - Contains at least one number
     * @param password the password to validate
     * @throws BadRequestException if password doesn't meet requirements
     */
    private void validatePassword(String password) {
        if (Objects.isNull(password)) {
            throw new BadRequestException("Password cannot be null");
        }
        
        String trimmedPassword = password.trim();
        if (trimmedPassword.isEmpty()) {
            throw new BadRequestException("Password cannot be empty");
        }
        
        if (trimmedPassword.length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters long");
        }
        
        // Check for at least one letter
        boolean hasLetter = trimmedPassword.matches(".*[A-Za-z].*");
        if (!hasLetter) {
            throw new BadRequestException("Password must contain at least one letter");
        }
        
        // Check for at least one number
        boolean hasNumber = trimmedPassword.matches(".*\\d.*");
        if (!hasNumber) {
            throw new BadRequestException("Password must contain at least one number");
        }
    }
}
