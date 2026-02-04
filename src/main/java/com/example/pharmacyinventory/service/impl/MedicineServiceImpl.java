package com.example.pharmacyinventory.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.pharmacyinventory.dto.MedicineDto;
import com.example.pharmacyinventory.dto.MedicinePriceDto;
import com.example.pharmacyinventory.dto.MinimalMedicineDto;
import com.example.pharmacyinventory.entity.Medicine;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.CategoryRepository;
import com.example.pharmacyinventory.repository.MedicineBatchRepository;
import com.example.pharmacyinventory.repository.MedicineRepository;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.security.CurrentUser;
import com.example.pharmacyinventory.service.MedicineService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MedicineServiceImpl implements MedicineService {
    private final MedicineRepository medicineRepository;
    private final PharmacyRepository pharmacyRepository;
    private final CategoryRepository categoryRepository;
    private final MedicineBatchRepository medicineBatchRepository;

    public MedicineServiceImpl(
            MedicineRepository medicineRepository,
            PharmacyRepository pharmacyRepository,
            CategoryRepository categoryRepository,
            MedicineBatchRepository medicineBatchRepository
    ) {
        this.medicineRepository = medicineRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.categoryRepository = categoryRepository;
        this.medicineBatchRepository = medicineBatchRepository;
    }

    @Override
    public MedicineDto create(MedicineDto dto) {
        UUID pharmacyId = requirePharmacyId();
        Medicine medicine = new Medicine();
        medicine.setPharmacyId(pharmacyId);
        applyDto(medicine, dto);
        Medicine saved = medicineRepository.save(medicine);
        return toDto(saved);
    }

    @Override
    public MedicineDto getById(UUID id) {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found");
        }
        Medicine medicine = medicineRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found"));
        return toDto(medicine);
    }

    @Override
    public List<MedicineDto> getAll() {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        return medicineRepository.findAllByPharmacyId(pharmacyId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<MinimalMedicineDto> getMinimal() {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        return medicineRepository.findAllByPharmacyId(pharmacyId).stream()
                .map(this::toMinimalDto)
                .toList();
    }

    @Override
    public List<MedicinePriceDto> getPrices() {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        List<Medicine> medicines = medicineRepository.findAllByPharmacyId(pharmacyId);
        List<UUID> medicineIds = medicines.stream().map(Medicine::getId).toList();
        if (medicineIds.isEmpty()) {
            return List.of();
        }
        var latestPrices = medicineBatchRepository.findLatestPurchasePrices(pharmacyId, medicineIds);
        java.util.Map<UUID, java.math.BigDecimal> priceMap = new java.util.HashMap<>();
        for (Object[] row : latestPrices) {
            priceMap.put((UUID) row[0], (java.math.BigDecimal) row[1]);
        }
        return medicines.stream().map(medicine -> {
            MedicinePriceDto dto = new MedicinePriceDto();
            dto.setMedicineId(medicine.getId());
            dto.setPrice(priceMap.getOrDefault(medicine.getId(), java.math.BigDecimal.ZERO));
            return dto;
        }).toList();
    }

    @Override
    public MedicineDto update(UUID id, MedicineDto dto) {
        UUID pharmacyId = requirePharmacyId();
        Medicine medicine = medicineRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found"));
        applyDto(medicine, dto);
        Medicine saved = medicineRepository.save(medicine);
        return toDto(saved);
    }

    @Override
    public void delete(UUID id) {
        UUID pharmacyId = requirePharmacyId();
        Medicine medicine = medicineRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found"));
        medicineRepository.delete(medicine);
    }

    private void applyDto(Medicine medicine, MedicineDto dto) {
        if (dto.getCategory() == null || dto.getCategory().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is required");
        }
        if (!categoryRepository.existsByNameIgnoreCase(dto.getCategory().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found");
        }
        medicine.setName(dto.getName());
        medicine.setManufacturer(dto.getManufacturer());
        medicine.setCategory(dto.getCategory().trim());
        medicine.setBarcode(dto.getBarcode());
    }

    private MedicineDto toDto(Medicine medicine) {
        MedicineDto dto = new MedicineDto();
        dto.setId(medicine.getId());
        dto.setName(medicine.getName());
        dto.setManufacturer(medicine.getManufacturer());
        dto.setCategory(medicine.getCategory());
        dto.setBarcode(medicine.getBarcode());
        return dto;
    }

    private MinimalMedicineDto toMinimalDto(Medicine medicine) {
        MinimalMedicineDto dto = new MinimalMedicineDto();
        dto.setId(medicine.getId());
        dto.setName(medicine.getName());
        dto.setCategory(medicine.getCategory());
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
}
