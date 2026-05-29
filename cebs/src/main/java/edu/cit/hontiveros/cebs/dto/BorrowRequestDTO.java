package edu.cit.hontiveros.cebs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class BorrowRequestDTO {
    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotNull(message = "Equipment ID is required")
    private Long equipmentId;

    @NotBlank(message = "Request date is required")
    private String requestDate;

    @NotBlank(message = "Return date is required")
    private String returnDate;

    @NotBlank(message = "Purpose is required")
    private String purpose;
}