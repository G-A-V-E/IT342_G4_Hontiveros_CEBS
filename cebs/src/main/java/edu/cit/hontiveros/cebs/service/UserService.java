package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.RegisterRequest;
import edu.cit.hontiveros.cebs.model.User;
import java.util.List;
import java.util.UUID;

public interface UserService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
    List<User> getAllUsers();
    User updateRole(UUID userId, String role);
    User verifyEmail(String token);
    void resendVerificationEmail(String email);
}
