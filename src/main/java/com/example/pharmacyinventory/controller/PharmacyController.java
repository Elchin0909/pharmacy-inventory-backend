package com.example.pharmacyinventory.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.PharmacyDto;
import com.example.pharmacyinventory.service.PharmacyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/platform/pharmacies")
@org.springframework.security.access.prepost.PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class PharmacyController {
    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @PostMapping
    public PharmacyDto create(@Valid @RequestBody PharmacyDto dto) {
        return pharmacyService.create(dto);
    }

    @GetMapping("/{id}")
    public PharmacyDto getById(@PathVariable UUID id) {
        return pharmacyService.getById(id);
    }

    @PutMapping("/{id}")
    public PharmacyDto update(@PathVariable UUID id, @Valid @RequestBody PharmacyDto dto) {
        return pharmacyService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        pharmacyService.delete(id);
    }
}
