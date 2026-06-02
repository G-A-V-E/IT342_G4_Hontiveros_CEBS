package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.config.JwtUtils;
import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.RegisterRequest;
import edu.cit.hontiveros.cebs.exception.BadRequestException;
import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import edu.cit.hontiveros.cebs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        // Validate password before processing
        validatePassword(request.getPassword());

        User user = new User();
        user.setEmail(request.getEmail());
        
        // Encode password and validate the encoded result
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        if (encodedPassword == null || encodedPassword.trim().isEmpty()) {
            throw new BadRequestException("Password encoding failed");
        }
        user.setPassword(encodedPassword);
        
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole("user");

        user = userRepository.save(user);

        String token = jwtUtils.generateToken(user.getEmail());
        return buildAuthResponse(user, token);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        // Validate password before attempting to match
        validatePassword(request.getPassword());
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        // Ensure stored password is not null before matching
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new BadRequestException("Invalid email or password");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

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
            throw new BadRequestException("Invalid role value");
        }

        user.setRole(role.toLowerCase());
        return userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        AuthResponse.UserDTO dto = new AuthResponse.UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setRole(user.getRole());
        return new AuthResponse(token, dto);
    }

    /**
     * Validates that the password is not null and meets minimum requirements:
     * - At least 8 characters long
     * - Contains at least one letter
     * - Contains at least one number
     * @param password the password to validate
     * @throws BadRequestException if password is null, empty, or doesn't meet requirements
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