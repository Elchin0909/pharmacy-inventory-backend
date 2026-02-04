package com.example.pharmacyinventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicinePriceDto {
    private UUID medicineId;
    private BigDecimal price;
}
