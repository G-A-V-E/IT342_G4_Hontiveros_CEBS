package edu.cit.hontiveros.cebs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private UserDTO user;

    @Data
    public static class UserDTO {
        private UUID id;
        private String email;
        private String firstName;
        private String lastName;
        private String role;
        private boolean emailVerified;
    }
}