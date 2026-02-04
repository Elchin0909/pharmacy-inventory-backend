package com.example.pharmacyinventory.service;

import java.time.LocalDate;
import java.util.UUID;

import com.example.pharmacyinventory.dto.DashboardSummaryDto;
import com.example.pharmacyinventory.dto.MedicineStatsDto;

public interface DashboardService {
    DashboardSummaryDto getSummary();

    MedicineStatsDto getMedicineStats(UUID medicineId, LocalDate from, LocalDate to);
}
