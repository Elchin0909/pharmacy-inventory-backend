package com.example.pharmacyinventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseItemDto {
    private UUID id;
    private UUID medicineId;
    private UUID batchId;
    private int quantity;
    private BigDecimal purchasePrice;
    private LocalDate expiryDate;
    private String batchNumber;
}
