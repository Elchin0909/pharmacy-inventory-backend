package com.example.pharmacyinventory.service;

import java.util.UUID;

import com.example.pharmacyinventory.dto.PharmacyDto;

public interface PharmacyService {
    PharmacyDto create(PharmacyDto dto);

    PharmacyDto getById(UUID id);

    PharmacyDto update(UUID id, PharmacyDto dto);

    void delete(UUID id);
}
