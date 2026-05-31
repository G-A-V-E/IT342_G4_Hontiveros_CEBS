package edu.cit.hontiveros.cebs.security;

import edu.cit.hontiveros.cebs.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    public static Optional<Authentication> currentAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated);
    }

    public static Optional<String> currentUsername() {
        return currentAuthentication().map(Authentication::getName);
    }

    public static boolean hasRole(Authentication authentication, String role) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String normalized = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        return authorities.stream().anyMatch(a -> normalized.equalsIgnoreCase(a.getAuthority()));
    }

    public static UUID userId(User user) {
        return user != null ? user.getId() : null;
    }
}