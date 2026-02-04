package com.example.pharmacyinventory.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardSummaryDto {
    private long totalIn;
    private long totalOut;
    private long currentStock;
    private long expiredCount;
    private long expiringSoonCount;
}
