package com.example.pharmacyinventory.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.BatchCreateDto;
import com.example.pharmacyinventory.dto.BatchDto;
import com.example.pharmacyinventory.entity.Medicine;
import com.example.pharmacyinventory.entity.MedicineBatch;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.MedicineBatchRepository;
import com.example.pharmacyinventory.repository.MedicineRepository;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import java.time.Instant;

@RestController
@RequestMapping("/api/batches")
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER','PLATFORM_ADMIN')")
public class BatchController {
    private final MedicineBatchRepository medicineBatchRepository;
    private final MedicineRepository medicineRepository;
    private final PharmacyRepository pharmacyRepository;

    public BatchController(
            MedicineBatchRepository medicineBatchRepository,
            MedicineRepository medicineRepository,
            PharmacyRepository pharmacyRepository
    ) {
        this.medicineBatchRepository = medicineBatchRepository;
        this.medicineRepository = medicineRepository;
        this.pharmacyRepository = pharmacyRepository;
    }

    @GetMapping
    public List<BatchDto> getAll() {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        return medicineBatchRepository.findAllByPharmacyId(pharmacyId).stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/by-medicine/{medicineId}")
    public List<BatchDto> getByMedicine(@PathVariable UUID medicineId) {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        return medicineBatchRepository.findAllByPharmacyIdAndMedicine_Id(pharmacyId, medicineId).stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/expired")
    public List<BatchDto> getExpired() {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        LocalDate today = LocalDate.now();
        return medicineBatchRepository.findExpiredBatches(pharmacyId, today).stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/expiring-soon")
    public List<BatchDto> getExpiringSoon(@RequestParam(name = "days", defaultValue = "30") int days) {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(days);
        return medicineBatchRepository.findExpiringSoonBatches(pharmacyId, today, endDate).stream()
                .map(this::toDto)
                .toList();
    }

    @PostMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER')")
    public BatchDto create(@Valid @RequestBody BatchCreateDto request) {
        UUID pharmacyId = CurrentUser.pharmacyId();
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pharmacy context required");
        }
        Medicine medicine = medicineRepository.findByIdAndPharmacyId(request.getMedicineId(), pharmacyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));

        MedicineBatch batch = new MedicineBatch();
        batch.setPharmacyId(pharmacyId);
        batch.setMedicine(medicine);
        batch.setBatchNumber(request.getBatchNumber().trim());
        batch.setExpiryDate(request.getExpiryDate());
        batch.setPurchasePrice(request.getPurchasePrice());
        batch.setQuantityReceived(request.getQuantityReceived());
        batch.setQuantityRemaining(request.getQuantityReceived());
        batch.setReceivedAt(Instant.now());

        return toDto(medicineBatchRepository.save(batch));
    }

    private BatchDto toDto(MedicineBatch batch) {
        BatchDto dto = new BatchDto();
        dto.setId(batch.getId());
        dto.setBatchNumber(batch.getBatchNumber());
        dto.setExpiryDate(batch.getExpiryDate());
        dto.setQuantityRemaining(batch.getQuantityRemaining());
        dto.setPurchasePrice(batch.getPurchasePrice());
        return dto;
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
}
