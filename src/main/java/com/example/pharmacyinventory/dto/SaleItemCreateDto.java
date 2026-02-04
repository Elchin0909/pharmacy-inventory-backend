package com.example.pharmacyinventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemCreateDto {
    @NotNull
    private UUID medicineId;

    @Positive
    private int quantity;

    @NotNull
    @Positive
    private BigDecimal salePrice;
}
