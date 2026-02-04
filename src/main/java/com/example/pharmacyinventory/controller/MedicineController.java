package com.example.pharmacyinventory.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.MedicineDto;
import com.example.pharmacyinventory.service.MedicineService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {
    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @PostMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER')")
    public MedicineDto create(@Valid @RequestBody MedicineDto dto) {
        return medicineService.create(dto);
    }

    @GetMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER','PLATFORM_ADMIN')")
    public MedicineDto getById(@PathVariable UUID id) {
        return medicineService.getById(id);
    }

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER','PLATFORM_ADMIN')")
    public List<MedicineDto> getAll() {
        return medicineService.getAll();
    }

    @GetMapping("/minimal")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER','CASHIER','PLATFORM_ADMIN')")
    public List<com.example.pharmacyinventory.dto.MinimalMedicineDto> getMinimal() {
        return medicineService.getMinimal();
    }

    @GetMapping("/prices")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER','CASHIER','PLATFORM_ADMIN')")
    public List<com.example.pharmacyinventory.dto.MedicinePriceDto> getPrices() {
        return medicineService.getPrices();
    }

    @PutMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER')")
    public MedicineDto update(@PathVariable UUID id, @Valid @RequestBody MedicineDto dto) {
        return medicineService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER')")
    public void delete(@PathVariable UUID id) {
        medicineService.delete(id);
    }
}
