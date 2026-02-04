package com.example.pharmacyinventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BatchCreateDto {
    @NotNull
    private UUID medicineId;

    @NotBlank
    private String batchNumber;

    @NotNull
    private LocalDate expiryDate;

    @NotNull
    @Positive
    private BigDecimal purchasePrice;

    @Positive
    private int quantityReceived;
}
