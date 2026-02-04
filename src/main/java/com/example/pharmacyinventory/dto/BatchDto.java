package com.example.pharmacyinventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BatchDto {
    private UUID id;
    private String batchNumber;
    private LocalDate expiryDate;
    private int quantityRemaining;
    private BigDecimal purchasePrice;
}
