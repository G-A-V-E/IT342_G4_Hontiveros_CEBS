package edu.cit.hontiveros.cebs.controller;

import edu.cit.hontiveros.cebs.dto.ResponseDTO;
import edu.cit.hontiveros.cebs.model.BorrowRequest;
import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.service.BorrowService;
import edu.cit.hontiveros.cebs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final BorrowService borrowService;

    @GetMapping("/users")
    public ResponseEntity<ResponseDTO<List<User>>> getAllUsers() {
        return ResponseEntity.ok(ResponseDTO.ok(userService.getAllUsers()));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<ResponseDTO<User>> updateRole(@PathVariable UUID id, @RequestParam String role) {
        return ResponseEntity.ok(ResponseDTO.ok(userService.updateRole(id, role)));
    }

    @GetMapping("/requests")
    public ResponseEntity<ResponseDTO<List<BorrowRequest>>> getAllRequests() {
        return ResponseEntity.ok(ResponseDTO.ok(borrowService.getAllRequests()));
    }
}
