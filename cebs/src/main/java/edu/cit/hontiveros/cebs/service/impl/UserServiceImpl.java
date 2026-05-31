package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.LogoutRequest;
import edu.cit.hontiveros.cebs.dto.RefreshRequest;
import edu.cit.hontiveros.cebs.dto.RegisterRequest;
import edu.cit.hontiveros.cebs.dto.UserResponse;
import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.RefreshToken;
import edu.cit.hontiveros.cebs.model.TokenBlacklist;
import edu.cit.hontiveros.cebs.model.TokenType;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.RefreshTokenRepository;
import edu.cit.hontiveros.cebs.repository.TokenBlacklistRepository;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import edu.cit.hontiveros.cebs.security.JwtUtils;
import edu.cit.hontiveros.cebs.service.UserService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final int DEFAULT_MAX_FAILED_LOGIN_ATTEMPTS = 5;
    private static final Duration DEFAULT_LOCK_DURATION = Duration.ofMinutes(15);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Value("${app.security.auth.max-failed-login-attempts:5}")
    private int maxFailedLoginAttempts = DEFAULT_MAX_FAILED_LOGIN_ATTEMPTS;

    @Value("${app.security.auth.lock-duration-minutes:15}")
    private long lockDurationMinutes = DEFAULT_LOCK_DURATION.toMinutes();

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        validatePasswordPolicy(request.getPassword());

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(sanitizeName(request.getFirstName()))
                .lastName(sanitizeName(request.getLastName()))
                .role("user")
                .enabled(true)
                .build();

        user = userRepository.save(user);
        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.getEmail()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (user.isAccountLocked()) {
            throw new IllegalArgumentException("Account is temporarily locked. Please try again later.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            user.registerLoginFailure(maxFailedLoginAttempts, Duration.ofMinutes(lockDurationMinutes));
            userRepository.save(user);
            throw new IllegalArgumentException("Invalid email or password");
        }

        user.clearLockout();
        userRepository.save(user);
        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String refreshTokenValue = request.getRefreshToken();
        if (!jwtUtils.isTokenValid(refreshTokenValue, TokenType.REFRESH)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        String tokenHash = hashToken(refreshTokenValue);
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (storedToken.isRevoked() || storedToken.isExpired() || tokenBlacklistRepository.existsByJti(storedToken.getJti())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        User user = userRepository.findById(storedToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.isAccountLocked()) {
            throw new IllegalArgumentException("Account is temporarily locked. Please try again later.");
        }

        revokeRefreshToken(storedToken);
        tokenBlacklistRepository.save(TokenBlacklist.builder()
                .jti(storedToken.getJti())
                .tokenType(TokenType.REFRESH)
                .expiresAt(storedToken.getExpiresAt())
                .build());

        return issueTokens(user);
    }

    @Override
    @Transactional
    public void logout(String accessToken, LogoutRequest request) {
        if (accessToken != null && jwtUtils.isTokenValid(accessToken, TokenType.ACCESS)) {
            blacklistToken(accessToken, TokenType.ACCESS);
        }

        if (request != null && request.getRefreshToken() != null && !request.getRefreshToken().isBlank()) {
            String refreshTokenValue = request.getRefreshToken();
            if (jwtUtils.isTokenValid(refreshTokenValue, TokenType.REFRESH)) {
                String tokenHash = hashToken(refreshTokenValue);
                refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(storedToken -> {
                    revokeRefreshToken(storedToken);
                    blacklistStoredToken(storedToken, TokenType.REFRESH);
                });
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional
    public User updateRole(UUID userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String normalizedRole = normalizeRole(role);
        if (!List.of("user", "admin").contains(normalizedRole)) {
            throw new IllegalArgumentException("Invalid role value");
        }

        user.setRole(normalizedRole);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public Page<User> list(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new AccessDeniedException("Authentication required");
        }
        return findByEmail(authentication.getName());
    }

    @Transactional
    public User createUser(String email, String rawPassword, String firstName, String lastName, String role) {
        String normalizedEmail = normalizeEmail(email);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Email already exists");
        }

        validatePasswordPolicy(rawPassword);

        User user = User.builder()
                .email(normalizedEmail)
                .password(passwordEncoder.encode(rawPassword))
                .firstName(sanitizeName(firstName))
                .lastName(sanitizeName(lastName))
                .role(normalizeRole(role))
                .enabled(true)
                .build();

        return userRepository.save(user);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtUtils.generateAccessToken(user);
        String refreshToken = jwtUtils.generateRefreshToken(user);

        persistRefreshToken(user.getId(), refreshToken, TokenType.REFRESH);
        return AuthResponse.of(
                accessToken,
                refreshToken,
                jwtUtils.getAccessTokenTtlMs(),
                jwtUtils.getRefreshTokenTtlMs(),
                UserResponse.from(user)
        );
    }

    private void persistRefreshToken(UUID userId, String refreshToken, TokenType tokenType) {
        refreshTokenRepository.save(RefreshToken.builder()
                .userId(userId)
                .jti(jwtUtils.extractJti(refreshToken))
                .tokenHash(hashToken(refreshToken))
                .expiresAt(jwtUtils.extractExpiration(refreshToken))
                .build());
    }

    private void revokeRefreshToken(RefreshToken refreshToken) {
        if (refreshToken == null || refreshToken.isRevoked()) {
            return;
        }
        refreshToken.revoke();
        refreshTokenRepository.save(refreshToken);
    }

    private void blacklistToken(String token, TokenType expectedTokenType) {
        if (!jwtUtils.isTokenValid(token, expectedTokenType)) {
            return;
        }
        blacklistStoredToken(jwtUtils.extractJti(token), expectedTokenType, jwtUtils.extractExpiration(token));
    }

    private void blacklistStoredToken(RefreshToken refreshToken, TokenType tokenType) {
        blacklistStoredToken(refreshToken.getJti(), tokenType, refreshToken.getExpiresAt());
    }

    private void blacklistStoredToken(String jti, TokenType tokenType, LocalDateTime expiresAt) {
        if (jti == null || tokenBlacklistRepository.existsByJti(jti)) {
            return;
        }

        tokenBlacklistRepository.save(TokenBlacklist.builder()
                .jti(jti)
                .tokenType(tokenType)
                .expiresAt(expiresAt)
                .build());
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Unable to hash token", ex);
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String normalizeRole(String role) {
        return role == null ? "user" : role.trim().toLowerCase();
    }

    private String sanitizeName(String value) {
        return value == null ? null : value.trim();
    }

    private void validatePasswordPolicy(String password) {
        if (Objects.isNull(password) || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String trimmed = password.trim();
        if (trimmed.length() < 8 || trimmed.length() > 128) {
            throw new IllegalArgumentException("Password must be between 8 and 128 characters");
        }

        if (!trimmed.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).+$")) {
            throw new IllegalArgumentException("Password must contain uppercase, lowercase, number, and special character");
        }
    }
}