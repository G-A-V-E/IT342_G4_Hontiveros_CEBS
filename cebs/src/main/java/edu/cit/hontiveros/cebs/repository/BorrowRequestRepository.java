package edu.cit.hontiveros.cebs.repository;

import edu.cit.hontiveros.cebs.model.BorrowRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Long> {
    Page<BorrowRequest> findByUser_Id(UUID userId, Pageable pageable);
    Page<BorrowRequest> findByStatusIgnoreCase(String status, Pageable pageable);
}