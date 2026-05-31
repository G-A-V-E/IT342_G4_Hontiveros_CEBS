package edu.cit.hontiveros.cebs.dto;

public record EquipmentResponse(
        Long id,
        String name,
        String description,
        Integer quantityAvailable,
        String status,
        String category,
        String imageUrl
) {
}