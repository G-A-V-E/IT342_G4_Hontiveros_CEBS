package edu.cit.hontiveros.cebs.dto;

import java.time.LocalDate;

public record BorrowRequestResponse(
        Long id,
        UserSummaryResponse user,
        EquipmentResponse equipment,
        LocalDate requestDate,
        LocalDate returnDate,
        String purpose,
        String status
) {
}