package edu.cit.hontiveros.cebs.service;

import edu.cit.hontiveros.cebs.dto.BorrowRequestDTO;
import edu.cit.hontiveros.cebs.model.BorrowRequest;
import java.util.List;
import java.util.UUID;

public interface BorrowService {
    BorrowRequest create(BorrowRequestDTO dto);
    List<BorrowRequest> getMyRequests(UUID userId);
    List<BorrowRequest> getAllRequests();
    BorrowRequest approve(Long requestId);
    BorrowRequest reject(Long requestId);
    BorrowRequest returnItem(Long requestId);
    
    /**
     * Send email reminder for a specific borrow request
     * @param requestId the borrow request ID
     */
    void sendReminder(Long requestId);
}
