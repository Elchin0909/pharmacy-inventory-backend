package com.example.pharmacyinventory.service;

import java.util.List;

import com.example.pharmacyinventory.dto.SaleCreateDto;
import com.example.pharmacyinventory.dto.SaleDto;

public interface SaleService {
    SaleDto create(SaleCreateDto dto);

    List<SaleDto> getAll();
}
