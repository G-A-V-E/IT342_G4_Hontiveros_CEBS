package edu.cit.hontiveros.cebs.controller;

import edu.cit.hontiveros.cebs.dto.AuthRequest;
import edu.cit.hontiveros.cebs.dto.AuthResponse;
import edu.cit.hontiveros.cebs.dto.LogoutRequest;
import edu.cit.hontiveros.cebs.dto.RefreshRequest;
import edu.cit.hontiveros.cebs.dto.RegisterRequest;
import edu.cit.hontiveros.cebs.dto.ResponseDTO;
import edu.cit.hontiveros.cebs.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @PostMapping("/refresh")
    public ResponseEntity<ResponseDTO<AuthResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(ResponseDTO.ok(userService.refresh(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ResponseDTO<Map<String, String>>> logout(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody(required = false) LogoutRequest request,
            HttpServletRequest httpRequest
    ) {
        String accessToken = extractBearerToken(authorizationHeader);
        LogoutRequest logoutRequest = request == null ? LogoutRequest.builder().build() : request;
        userService.logout(accessToken, logoutRequest);
        return ResponseEntity.ok(ResponseDTO.ok(Map.of("message", "Logout successful")));
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }
        return authorizationHeader.substring(7);
    }
}