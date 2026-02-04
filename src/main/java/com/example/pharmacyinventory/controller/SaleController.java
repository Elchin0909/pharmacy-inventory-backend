package com.example.pharmacyinventory.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.SaleCreateDto;
import com.example.pharmacyinventory.dto.SaleDto;
import com.example.pharmacyinventory.service.SaleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sales")
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CASHIER','PHARMACIST','PHARMACY_USER')")
public class SaleController {
    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    public SaleDto create(@Valid @RequestBody SaleCreateDto dto) {
        return saleService.create(dto);
    }

    @GetMapping
    public List<SaleDto> getAll() {
        return saleService.getAll();
    }
}
