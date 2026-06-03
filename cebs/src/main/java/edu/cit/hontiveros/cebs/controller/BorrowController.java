package edu.cit.hontiveros.cebs.controller;

import edu.cit.hontiveros.cebs.dto.BorrowRequestDTO;
import edu.cit.hontiveros.cebs.dto.ResponseDTO;
import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.service.BorrowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    public ResponseEntity<ResponseDTO<BorrowRequest>> create(@Valid @RequestBody BorrowRequestDTO dto) {
        return ResponseEntity.ok(ResponseDTO.ok(borrowService.create(dto)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ResponseDTO<List<BorrowRequest>>> getMyRequests(@PathVariable UUID userId) {
        return ResponseEntity.ok(ResponseDTO.ok(borrowService.getMyRequests(userId)));
    }

    @GetMapping
    public ResponseEntity<ResponseDTO<List<BorrowRequest>>> getAllRequests() {
        return ResponseEntity.ok(ResponseDTO.ok(borrowService.getAllRequests()));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ResponseDTO<BorrowRequest>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseDTO.ok(borrowService.approve(id)));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ResponseDTO<BorrowRequest>> reject(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseDTO.ok(borrowService.reject(id)));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<ResponseDTO<BorrowRequest>> returnItem(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseDTO.ok(borrowService.returnItem(id)));
    }

    @PostMapping("/{id}/reminder")
    public ResponseEntity<ResponseDTO<String>> sendReminder(@PathVariable Long id) {
        borrowService.sendReminder(id);
        return ResponseEntity.ok(ResponseDTO.ok("Reminder email sent successfully"));
    }
}
