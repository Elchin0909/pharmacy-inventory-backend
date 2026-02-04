package com.example.pharmacyinventory.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleDto {
    private UUID id;
    private Instant soldAt;
    private UUID soldBy;
    private List<SaleItemDto> items;
}
