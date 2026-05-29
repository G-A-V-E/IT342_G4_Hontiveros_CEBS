package edu.cit.hontiveros.cebs.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EquipmentDTO {
    @NotBlank(message = "Name is required")
    private String name;

    private String description;
    private Long categoryId;
    private Integer quantityAvailable;
    private String status;
    private String imageUrl;
}