package edu.cit.hontiveros.cebs.dto;

import edu.cit.hontiveros.cebs.model.User;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private boolean enabled;
    private boolean locked;
    private LocalDateTime lockedUntil;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .locked(user.isAccountLocked())
                .lockedUntil(user.getLockedUntil())
                .build();
    }
}