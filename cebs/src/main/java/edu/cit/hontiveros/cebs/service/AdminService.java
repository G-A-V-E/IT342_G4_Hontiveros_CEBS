package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.BorrowRequestRepository;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final BorrowRequestRepository borrowRequestRepository;

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUserRole(UUID userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        
        // Optional: Validate role value
        if (!List.of("user", "admin").contains(role.toLowerCase())) {
            throw new IllegalArgumentException("Invalid role. Allowed: user, admin");
        }
        
        user.setRole(role.toLowerCase());
        return userRepository.save(user);
    }

    // Get all borrow requests
    public List<BorrowRequest> getAllRequests() {
        return borrowRequestRepository.findAll();
    }

    public List<BorrowRequest> getRequestsByStatus(String status) {
        // We will add this method to BorrowRequestRepository below
        return borrowRequestRepository.findByStatus(status);
    }
}