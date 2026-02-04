package com.example.pharmacyinventory.service;

import java.util.List;
import java.util.UUID;

import com.example.pharmacyinventory.dto.MedicineDto;
import com.example.pharmacyinventory.dto.MedicinePriceDto;
import com.example.pharmacyinventory.dto.MinimalMedicineDto;

public interface MedicineService {
    MedicineDto create(MedicineDto dto);

    MedicineDto getById(UUID id);

    List<MedicineDto> getAll();

    List<MinimalMedicineDto> getMinimal();

    List<MedicinePriceDto> getPrices();

    MedicineDto update(UUID id, MedicineDto dto);

    void delete(UUID id);
}
