package com.example.pharmacyinventory.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseDto {
    private UUID id;
    private UUID supplierId;
    private Instant createdAt;
    private UUID createdBy;
    private List<PurchaseItemDto> items;
}
