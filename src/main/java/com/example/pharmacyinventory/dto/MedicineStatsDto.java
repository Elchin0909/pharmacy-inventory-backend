package com.example.pharmacyinventory.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicineStatsDto {
    private long inQty;
    private long outQty;
    private long currentRemaining;
    private List<BatchStatsDto> batches;
}
