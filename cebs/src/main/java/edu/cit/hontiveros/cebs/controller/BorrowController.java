package edu.cit.hontiveros.cebs.controller;

import edu.cit.hontiveros.cebs.dto.BorrowRequestCreateRequest;
import edu.cit.hontiveros.cebs.dto.BorrowRequestResponse;
import edu.cit.hontiveros.cebs.dto.PageResponse;
import edu.cit.hontiveros.cebs.service.impl.BorrowServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/borrow-requests")
@RequiredArgsConstructor
public class BorrowController {
    private final BorrowServiceImpl borrowService;

    @GetMapping
    public ResponseEntity<PageResponse<BorrowRequestResponse>> list(
            Authentication authentication,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(borrowService.list(authentication, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowRequestResponse> getById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(borrowService.getById(id, authentication));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<BorrowRequestResponse> create(@Valid @RequestBody BorrowRequestCreateRequest request, Authentication authentication) {
        return ResponseEntity.ok(borrowService.create(request, authentication));
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, Authentication authentication) {
        borrowService.cancel(id, authentication);
        return ResponseEntity.noContent().build();
    }
}