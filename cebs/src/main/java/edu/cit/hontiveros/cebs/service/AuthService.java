package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.security.JwtUtils;
import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.UserResponse;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthResponse register(AuthRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName("User");
        user.setLastName("Account");
        user.setRole("user");

        user = userRepository.save(user);
        String token = jwtUtils.generateAccessToken(user);

        return AuthResponse.of(token, null, 0L, 0L, UserResponse.from(user));
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtils.generateAccessToken(user);
        return AuthResponse.of(token, null, 0L, 0L, UserResponse.from(user));
    }
}
