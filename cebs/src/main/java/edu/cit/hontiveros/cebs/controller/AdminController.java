package edu.cit.hontiveros.cebs.controller;

import edu.cit.hontiveros.cebs.dto.BorrowRequestResponse;
import edu.cit.hontiveros.cebs.dto.BorrowRequestStatusUpdateRequest;
import edu.cit.hontiveros.cebs.dto.PageResponse;
import edu.cit.hontiveros.cebs.dto.UserSummaryResponse;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.service.impl.BorrowServiceImpl;
import edu.cit.hontiveros.cebs.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserServiceImpl userService;
    private final BorrowServiceImpl borrowService;

    @GetMapping("/users")
    public ResponseEntity<PageResponse<UserSummaryResponse>> listUsers(@PageableDefault(size = 10, sort = "email") Pageable pageable) {
        Page<UserSummaryResponse> users = userService.list(pageable).map(this::toSummary);
        return ResponseEntity.ok(PageResponse.of(users));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<UserSummaryResponse> updateUserRole(
            @PathVariable UUID id,
            @RequestBody Map<String, String> request
    ) {
        User updatedUser = userService.updateRole(id, request.get("role"));
        return ResponseEntity.ok(toSummary(updatedUser));
    }

    @GetMapping("/borrow-requests")
    public ResponseEntity<PageResponse<BorrowRequestResponse>> listBorrowRequests(
            Authentication authentication,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(borrowService.list(authentication, status, pageable));
    }

    @PatchMapping("/borrow-requests/{id}/status")
    public ResponseEntity<BorrowRequestResponse> updateBorrowRequestStatus(
            @PathVariable Long id,
            @Valid @RequestBody BorrowRequestStatusUpdateRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(borrowService.updateStatus(id, request, authentication));
    }

    private UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
        );
    }
}
