package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.dto.BorrowRequestDTO;
import edu.cit.hontiveros.cebs.exception.BadRequestException;
import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.model.Equipment;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.BorrowRequestRepository;
import edu.cit.hontiveros.cebs.repository.EquipmentRepository;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import edu.cit.hontiveros.cebs.service.BorrowService;
import edu.cit.hontiveros.cebs.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BorrowServiceImpl implements BorrowService {

    private final BorrowRequestRepository borrowRepo;
    private final UserRepository userRepo;
    private final EquipmentRepository equipmentRepo;
    private final EmailService emailService;

    @Override
    @Transactional
    public BorrowRequest create(BorrowRequestDTO dto) {
        User user = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Equipment equipment = equipmentRepo.findById(dto.getEquipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));

        if (!"available".equals(equipment.getStatus())) {
            throw new BadRequestException("Equipment is not available for borrowing");
        }

        LocalDate reqDate = LocalDate.parse(dto.getRequestDate());
        LocalDate retDate = LocalDate.parse(dto.getReturnDate());

        if (retDate.isBefore(reqDate)) {
            throw new BadRequestException("Return date cannot be before request date");
        }

        boolean hasActive = borrowRepo.existsByUserIdAndEquipmentIdAndStatusIn(
                user.getId(), equipment.getId(), List.of("pending", "approved"));
        if (hasActive) {
            throw new BadRequestException("You already have an active request for this item");
        }

        BorrowRequest req = new BorrowRequest();
        req.setUser(user);
        req.setEquipment(equipment);
        req.setRequestDate(reqDate);
        req.setReturnDate(retDate);
        req.setPurpose(dto.getPurpose());
        req.setStatus("pending");

        return borrowRepo.save(req);
    }

    @Override
    public List<BorrowRequest> getMyRequests(UUID userId) {
        return borrowRepo.findByUserId(userId);
    }

    @Override
    public List<BorrowRequest> getAllRequests() {
        return borrowRepo.findAll();
    }

    @Override
    @Transactional
    public BorrowRequest approve(Long requestId) {
        BorrowRequest req = borrowRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (!"pending".equals(req.getStatus())) {
            throw new BadRequestException("Only pending requests can be approved");
        }

        Equipment eq = req.getEquipment();
        if (eq.getQuantityAvailable() < 1) {
            throw new BadRequestException("No stock left to approve");
        }

        eq.setQuantityAvailable(eq.getQuantityAvailable() - 1);
        eq.setStatus(eq.getQuantityAvailable() > 0 ? "available" : "unavailable");
        equipmentRepo.save(eq);

        req.setStatus("approved");
        BorrowRequest savedRequest = borrowRepo.save(req);

        // Send approval notification email
        try {
            emailService.sendApprovalNotification(savedRequest);
        } catch (Exception e) {
            log.warn("Failed to send approval notification email for request #{}", requestId);
        }

        return savedRequest;
    }

    @Override
    @Transactional
    public BorrowRequest reject(Long requestId) {
        BorrowRequest req = borrowRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (!"pending".equals(req.getStatus())) {
            throw new BadRequestException("Only pending requests can be rejected");
        }

        req.setStatus("rejected");
        BorrowRequest savedRequest = borrowRepo.save(req);

        // Send rejection notification email
        try {
            emailService.sendRejectionNotification(savedRequest);
        } catch (Exception e) {
            log.warn("Failed to send rejection notification email for request #{}", requestId);
        }

        return savedRequest;
    }

    @Override
    @Transactional
    public BorrowRequest returnItem(Long requestId) {
        BorrowRequest req = borrowRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (!"approved".equals(req.getStatus())) {
            throw new BadRequestException("Only approved items can be returned");
        }

        Equipment eq = req.getEquipment();
        eq.setQuantityAvailable(eq.getQuantityAvailable() + 1);
        eq.setStatus("available");
        equipmentRepo.save(eq);

        req.setStatus("returned");
        BorrowRequest savedRequest = borrowRepo.save(req);

        // Send return confirmation email
        try {
            emailService.sendReturnConfirmation(savedRequest);
        } catch (Exception e) {
            log.warn("Failed to send return confirmation email for request #{}", requestId);
        }

        return savedRequest;
    }

    @Override
    public void sendReminder(Long requestId) {
        BorrowRequest req = borrowRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow request not found"));

        if (!"approved".equals(req.getStatus())) {
            throw new BadRequestException("Only approved requests can have reminders sent");
        }

        // Send borrow reminder email
        emailService.sendBorrowReminder(req);
    }
}