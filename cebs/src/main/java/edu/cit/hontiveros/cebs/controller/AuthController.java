package edu.cit.hontiveros.cebs.controller;

import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.RegisterRequest;
import edu.cit.hontiveros.cebs.dto.ResponseDTO;
import edu.cit.hontiveros.cebs.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ResponseDTO<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(ResponseDTO.ok(userService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseDTO<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(ResponseDTO.ok(userService.login(request)));
    }
}
