package edu.cit.hontiveros.cebs.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BorrowRequestCreateRequest(
        @NotNull Long equipmentId,
        @NotNull @FutureOrPresent LocalDate requestDate,
        @NotNull LocalDate returnDate,
        @NotBlank @Size(max = 1000) String purpose
) {
    @AssertTrue(message = "Return date must be on or after the request date")
    public boolean isReturnDateValid() {
        return requestDate == null || returnDate == null || !returnDate.isBefore(requestDate);
    }
}