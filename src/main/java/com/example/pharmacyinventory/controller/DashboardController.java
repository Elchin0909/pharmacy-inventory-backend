package com.example.pharmacyinventory.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.DashboardSummaryDto;
import com.example.pharmacyinventory.dto.MedicineStatsDto;
import com.example.pharmacyinventory.service.DashboardService;

@RestController
@RequestMapping("/api")
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER','PLATFORM_ADMIN')")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard/summary")
    public DashboardSummaryDto summary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/medicines/{id}/stats")
    public MedicineStatsDto medicineStats(
            @PathVariable UUID id,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return dashboardService.getMedicineStats(id, from, to);
    }
}
