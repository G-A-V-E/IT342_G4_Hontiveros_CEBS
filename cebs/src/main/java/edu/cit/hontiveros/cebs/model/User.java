package edu.cit.hontiveros.cebs.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String role = "user";

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    private LocalDateTime lockedUntil;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void ensureDefaults() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (role == null || role.isBlank()) {
            role = "user";
        }
        role = role.toLowerCase();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (failedLoginAttempts < 0) {
            failedLoginAttempts = 0;
        }
    }

    @PreUpdate
    void touch() {
        updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        if (role != null) {
            role = role.toLowerCase();
        }
    }

    public boolean isAccountLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    public void clearLockout() {
        failedLoginAttempts = 0;
        lockedUntil = null;
    }

    public void registerLoginFailure(int maxFailedAttempts, java.time.Duration lockDuration) {
        failedLoginAttempts++;
        if (failedLoginAttempts >= maxFailedAttempts) {
            lockedUntil = LocalDateTime.now().plus(lockDuration);
            failedLoginAttempts = 0;
        }
    }
}