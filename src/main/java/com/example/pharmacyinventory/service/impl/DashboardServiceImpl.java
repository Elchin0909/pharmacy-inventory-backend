package com.example.pharmacyinventory.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import com.example.pharmacyinventory.entity.StockMovementType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.pharmacyinventory.dto.BatchStatsDto;
import com.example.pharmacyinventory.dto.DashboardSummaryDto;
import com.example.pharmacyinventory.dto.MedicineStatsDto;
import com.example.pharmacyinventory.entity.Medicine;
import com.example.pharmacyinventory.entity.MedicineBatch;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.MedicineRepository;
import com.example.pharmacyinventory.repository.DashboardMetricsRepository;
import com.example.pharmacyinventory.repository.MedicineBatchRepository;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.repository.StockMovementRepository;
import com.example.pharmacyinventory.security.CurrentUser;
import com.example.pharmacyinventory.service.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DashboardServiceImpl implements DashboardService {
    private final DashboardMetricsRepository dashboardMetricsRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final StockMovementRepository stockMovementRepository;
    private final MedicineRepository medicineRepository;
    private final PharmacyRepository pharmacyRepository;
    private final int expiringSoonDays;

    public DashboardServiceImpl(
            DashboardMetricsRepository dashboardMetricsRepository,
            MedicineBatchRepository medicineBatchRepository,
            StockMovementRepository stockMovementRepository,
            MedicineRepository medicineRepository,
            PharmacyRepository pharmacyRepository,
            @Value("${dashboard.expiring-soon-days:30}") int expiringSoonDays
    ) {
        this.dashboardMetricsRepository = dashboardMetricsRepository;
        this.medicineBatchRepository = medicineBatchRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.medicineRepository = medicineRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.expiringSoonDays = expiringSoonDays;
    }

    @Override
    public DashboardSummaryDto getSummary() {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return emptySummary();
        }
        LocalDate today = LocalDate.now();
        LocalDate soon = today.plusDays(expiringSoonDays);

        DashboardMetricsRepository.DashboardMetricsProjection metrics =
                dashboardMetricsRepository.fetchMetrics(pharmacyId, today, soon);
        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setTotalIn(metrics.getTotalIn());
        dto.setTotalOut(metrics.getTotalOut());
        dto.setCurrentStock(metrics.getCurrentStock());
        dto.setExpiredCount(metrics.getExpiredCount());
        dto.setExpiringSoonCount(metrics.getExpiringSoonCount());
        return dto;
    }

    @Override
    public MedicineStatsDto getMedicineStats(UUID medicineId, LocalDate from, LocalDate to) {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return emptyMedicineStats();
        }
        Medicine medicine = medicineRepository.findByIdAndPharmacyId(medicineId, pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found"));

        Instant start = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().minusMillis(1);

        long inQty = stockMovementRepository.sumQuantityByTypeAndMedicineAndDateRange(
                pharmacyId, medicine.getId(), StockMovementType.IN, start, end);
        long outQty = stockMovementRepository.sumQuantityByTypeAndMedicineAndDateRange(
                pharmacyId, medicine.getId(), StockMovementType.OUT, start, end);

        List<MedicineBatch> batches = medicineBatchRepository
                .findAllByPharmacyIdAndMedicine_Id(pharmacyId, medicine.getId());

        long currentRemaining = batches.stream()
                .mapToLong(MedicineBatch::getQuantityRemaining)
                .sum();

        MedicineStatsDto dto = new MedicineStatsDto();
        dto.setInQty(inQty);
        dto.setOutQty(outQty);
        dto.setCurrentRemaining(currentRemaining);
        dto.setBatches(batches.stream().map(this::toBatchDto).toList());
        return dto;
    }

    private BatchStatsDto toBatchDto(MedicineBatch batch) {
        BatchStatsDto dto = new BatchStatsDto();
        dto.setBatchId(batch.getId());
        dto.setBatchNumber(batch.getBatchNumber());
        dto.setExpiryDate(batch.getExpiryDate());
        dto.setQuantityRemaining(batch.getQuantityRemaining());
        return dto;
    }

    private UUID requirePharmacyId() {
        UUID pharmacyId = CurrentUser.pharmacyId();
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pharmacy context required");
        }
        return pharmacyId;
    }

    private UUID resolvePharmacyIdForRead() {
        UUID pharmacyId = CurrentUser.pharmacyId();
        UserRole role = CurrentUser.role();
        if (role == UserRole.PLATFORM_ADMIN || role == UserRole.ADMIN) {
            if (pharmacyId != null) {
                return pharmacyId;
            }
            return pharmacyRepository.findByCode("platform")
                    .map(pharmacy -> pharmacy.getId())
                    .orElse(null);
        }
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pharmacy context required");
        }
        return pharmacyId;
    }

    private DashboardSummaryDto emptySummary() {
        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setTotalIn(0L);
        dto.setTotalOut(0L);
        dto.setCurrentStock(0L);
        dto.setExpiredCount(0L);
        dto.setExpiringSoonCount(0L);
        return dto;
    }

    private MedicineStatsDto emptyMedicineStats() {
        MedicineStatsDto dto = new MedicineStatsDto();
        dto.setInQty(0L);
        dto.setOutQty(0L);
        dto.setCurrentRemaining(0L);
        dto.setBatches(List.of());
        return dto;
    }
}
