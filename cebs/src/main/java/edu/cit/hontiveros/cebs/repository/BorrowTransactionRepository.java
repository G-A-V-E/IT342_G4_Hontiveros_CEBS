package edu.cit.hontiveros.cebs.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.cit.hontiveros.cebs.model.BorrowTransaction;

import java.util.List;
import java.util.UUID;

public interface BorrowTransactionRepository extends JpaRepository<BorrowTransaction, Long> {
    List<BorrowTransaction> findByUserId(UUID userId);
    List<BorrowTransaction> findByStatus(String status);
}