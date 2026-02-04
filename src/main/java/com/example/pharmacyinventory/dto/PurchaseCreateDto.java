package com.example.pharmacyinventory.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseCreateDto {
    private UUID supplierId;

    @Valid
    @NotEmpty
    private List<PurchaseItemCreateDto> items;
}
