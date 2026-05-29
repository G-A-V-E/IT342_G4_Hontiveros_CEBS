package edu.cit.hontiveros.cebs.repository;

import edu.cit.hontiveros.cebs.model.BorrowRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Long> {

    // ✅ ADD THIS LINE — exactly as written
    boolean existsByUserIdAndEquipmentIdAndStatusIn(UUID userId, Long equipmentId, List<String> statuses);
    List<BorrowRequest> findByUserId(UUID userId);
    List<BorrowRequest> findByStatus(String status);
}