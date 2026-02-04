package com.example.pharmacyinventory.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.pharmacyinventory.dto.PharmacyDto;
import com.example.pharmacyinventory.service.PharmacyService;

@Service
public class PharmacyServiceImpl implements PharmacyService {
    @Override
    public PharmacyDto create(PharmacyDto dto) {
        return null;
    }

    @Override
    public PharmacyDto getById(UUID id) {
        return null;
    }

    @Override
    public PharmacyDto update(UUID id, PharmacyDto dto) {
        return null;
    }

    @Override
    public void delete(UUID id) {
    }
}
