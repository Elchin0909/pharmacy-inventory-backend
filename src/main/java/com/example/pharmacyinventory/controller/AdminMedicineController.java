package com.example.pharmacyinventory.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.AdminMedicineDto;
import com.example.pharmacyinventory.entity.Medicine;
import com.example.pharmacyinventory.repository.MedicineRepository;
import com.example.pharmacyinventory.repository.PharmacyRepository;

@RestController
@RequestMapping("/api/admin/medicines")
public class AdminMedicineController {
    private final MedicineRepository medicineRepository;
    private final PharmacyRepository pharmacyRepository;

    public AdminMedicineController(
            MedicineRepository medicineRepository,
            PharmacyRepository pharmacyRepository
    ) {
        this.medicineRepository = medicineRepository;
        this.pharmacyRepository = pharmacyRepository;
    }

    @GetMapping
    public List<AdminMedicineDto> getAll() {
        List<Medicine> medicines = medicineRepository.findAll();
        Map<UUID, String> pharmacyNames = pharmacyRepository.findAllById(
                medicines.stream().map(Medicine::getPharmacyId).distinct().toList()
        ).stream().collect(java.util.stream.Collectors.toMap(p -> p.getId(), p -> p.getName()));

        return medicines.stream().map(medicine -> {
            AdminMedicineDto dto = new AdminMedicineDto();
            dto.setId(medicine.getId());
            dto.setName(medicine.getName());
            dto.setManufacturer(medicine.getManufacturer());
            dto.setCategory(medicine.getCategory());
            dto.setPharmacyId(medicine.getPharmacyId());
            dto.setPharmacyName(pharmacyNames.get(medicine.getPharmacyId()));
            return dto;
        }).toList();
    }
}
