package com.example.pharmacyinventory.service;

import java.util.List;
import java.util.UUID;

import com.example.pharmacyinventory.dto.SupplierDto;

public interface SupplierService {
    SupplierDto create(SupplierDto dto);

    SupplierDto getById(UUID id);

    List<SupplierDto> getAll();

    SupplierDto update(UUID id, SupplierDto dto);

    void delete(UUID id);
}
