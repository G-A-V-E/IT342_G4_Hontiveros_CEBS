package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.LogoutRequest;
import edu.cit.hontiveros.cebs.dto.RefreshRequest;
import edu.cit.hontiveros.cebs.dto.RegisterRequest;
import edu.cit.hontiveros.cebs.model.User;
import java.util.List;
import java.util.UUID;

public interface UserService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);

    AuthResponse refresh(RefreshRequest request);

    void logout(String accessToken, LogoutRequest request);

    List<User> getAllUsers();

    User updateRole(UUID userId, String role);
}