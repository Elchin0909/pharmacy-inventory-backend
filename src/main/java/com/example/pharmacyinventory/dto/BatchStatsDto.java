package com.example.pharmacyinventory.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BatchStatsDto {
    private UUID batchId;
    private String batchNumber;
    private LocalDate expiryDate;
    private int quantityRemaining;
}
