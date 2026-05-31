package edu.cit.hontiveros.cebs.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EquipmentRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 1000) String description,
        @NotNull @Min(0) Integer quantityAvailable,
        @NotBlank @Size(max = 50) String status,
        @NotBlank @Size(max = 100) String category,
        @Size(max = 500) String imageUrl
) {
}