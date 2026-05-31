package edu.cit.hontiveros.cebs.dto;

import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        String role
) {
}