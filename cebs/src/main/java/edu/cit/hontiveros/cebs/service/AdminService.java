package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.BorrowRequestRepository;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final BorrowRequestRepository borrowRequestRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUserRole(UUID userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }

        String normalizedRole = role.trim().toLowerCase();
        if (!List.of("user", "admin").contains(normalizedRole)) {
            throw new IllegalArgumentException("Invalid role. Allowed: user, admin");
        }

        user.setRole(normalizedRole);
        return userRepository.save(user);
    }

    public List<BorrowRequest> getAllRequests() {
        return borrowRequestRepository.findAll();
    }

    public List<BorrowRequest> getRequestsByStatus(String status) {
        if (status == null || status.isBlank()) {
            return borrowRequestRepository.findAll();
        }

        return borrowRequestRepository.findAll().stream()
                .filter(request -> request.getStatus() != null && request.getStatus().equalsIgnoreCase(status.trim()))
                .toList();
    }
}
