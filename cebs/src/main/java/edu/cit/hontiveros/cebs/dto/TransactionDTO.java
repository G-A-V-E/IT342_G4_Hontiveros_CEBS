package edu.cit.hontiveros.cebs.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TransactionDTO {
    private Long borrowRequestId;
    private UUID userId;
    private Long equipmentId;
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private String status;
}