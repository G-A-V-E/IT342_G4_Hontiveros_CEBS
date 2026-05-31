package edu.cit.hontiveros.cebs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BorrowRequestStatusUpdateRequest(
        @NotBlank @Size(max = 50) String status,
        @Size(max = 1000) String reason
) {
}