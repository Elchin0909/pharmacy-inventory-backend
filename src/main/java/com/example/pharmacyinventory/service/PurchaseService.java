package com.example.pharmacyinventory.service;

import java.util.List;

import com.example.pharmacyinventory.dto.PurchaseCreateDto;
import com.example.pharmacyinventory.dto.PurchaseDto;

public interface PurchaseService {
    PurchaseDto create(PurchaseCreateDto dto);

    List<PurchaseDto> getAll();
}
