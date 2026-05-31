package edu.cit.hontiveros.cebs.service.impl;

import edu.cit.hontiveros.cebs.dto.BorrowRequestCreateRequest;
import edu.cit.hontiveros.cebs.dto.BorrowRequestResponse;
import edu.cit.hontiveros.cebs.dto.BorrowRequestStatusUpdateRequest;
import edu.cit.hontiveros.cebs.dto.EquipmentResponse;
import edu.cit.hontiveros.cebs.dto.PageResponse;
import edu.cit.hontiveros.cebs.dto.UserSummaryResponse;
import edu.cit.hontiveros.cebs.exception.ResourceNotFoundException;
import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.model.Equipment;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.BorrowRequestRepository;
import edu.cit.hontiveros.cebs.repository.EquipmentRepository;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import edu.cit.hontiveros.cebs.security.AuditLogService;
import edu.cit.hontiveros.cebs.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BorrowServiceImpl {
    private final BorrowRequestRepository borrowRequestRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PageResponse<BorrowRequestResponse> list(Authentication authentication, String status, Pageable pageable) {
        boolean admin = SecurityUtils.hasRole(authentication, "ADMIN");
        Page<BorrowRequest> page;

        if (admin) {
            page = status != null && !status.isBlank()
                    ? borrowRequestRepository.findByStatusIgnoreCase(status, pageable)
                    : borrowRequestRepository.findAll(pageable);
        } else {
            UUID userId = currentUserId(authentication);
            page = borrowRequestRepository.findByUser_Id(userId, pageable);
        }

        return PageResponse.of(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public BorrowRequestResponse getById(Long id, Authentication authentication) {
        BorrowRequest request = findBorrowRequest(id);
        assertCanAccess(authentication, request);
        return toResponse(request);
    }

    @Transactional
    public BorrowRequestResponse create(BorrowRequestCreateRequest request, Authentication authentication) {
        User user = currentUser(authentication);
        Equipment equipment = equipmentRepository.findById(request.equipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));

        BorrowRequest borrowRequest = BorrowRequest.builder()
                .user(user)
                .equipment(equipment)
                .requestDate(request.requestDate())
                .returnDate(request.returnDate())
                .purpose(request.purpose())
                .status("PENDING")
                .build();

        BorrowRequest saved = borrowRequestRepository.save(borrowRequest);
        auditLogService.log(authentication, "CREATE", "BorrowRequest", String.valueOf(saved.getId()), "SUCCESS", "Created borrow request");
        return toResponse(saved);
    }

    @Transactional
    public BorrowRequestResponse updateStatus(Long id, BorrowRequestStatusUpdateRequest request, Authentication authentication) {
        if (!SecurityUtils.hasRole(authentication, "ADMIN")) {
            throw new AccessDeniedException("Only administrators can update borrow request status");
        }

        BorrowRequest borrowRequest = findBorrowRequest(id);
        borrowRequest.setStatus(request.status());
        BorrowRequest saved = borrowRequestRepository.save(borrowRequest);
        auditLogService.log(authentication, "UPDATE", "BorrowRequest", String.valueOf(saved.getId()), "SUCCESS", "Updated status to " + request.status());
        return toResponse(saved);
    }

    @Transactional
    public void cancel(Long id, Authentication authentication) {
        BorrowRequest borrowRequest = findBorrowRequest(id);
        assertCanAccess(authentication, borrowRequest);
        borrowRequestRepository.delete(borrowRequest);
        auditLogService.log(authentication, "DELETE", "BorrowRequest", String.valueOf(id), "SUCCESS", "Cancelled borrow request");
    }

    private BorrowRequest findBorrowRequest(Long id) {
        return borrowRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow request not found"));
    }

    private void assertCanAccess(Authentication authentication, BorrowRequest borrowRequest) {
        if (SecurityUtils.hasRole(authentication, "ADMIN")) {
            return;
        }

        UUID currentUserId = currentUserId(authentication);
        if (!borrowRequest.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You do not have permission to access this borrow request");
        }
    }

    private UUID currentUserId(Authentication authentication) {
        return currentUser(authentication).getId();
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    private BorrowRequestResponse toResponse(BorrowRequest request) {
        return new BorrowRequestResponse(
                request.getId(),
                new UserSummaryResponse(
                        request.getUser().getId(),
                        request.getUser().getEmail(),
                        request.getUser().getFirstName(),
                        request.getUser().getLastName(),
                        request.getUser().getRole()
                ),
                new EquipmentResponse(
                        request.getEquipment().getId(),
                        request.getEquipment().getName(),
                        request.getEquipment().getDescription(),
                        request.getEquipment().getQuantityAvailable(),
                        request.getEquipment().getStatus(),
                        request.getEquipment().getCategory(),
                        request.getEquipment().getImageUrl()
                ),
                request.getRequestDate(),
                request.getReturnDate(),
                request.getPurpose(),
                request.getStatus()
        );
    }
}