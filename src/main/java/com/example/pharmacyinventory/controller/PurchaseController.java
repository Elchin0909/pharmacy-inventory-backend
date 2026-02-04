package com.example.pharmacyinventory.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.PurchaseCreateDto;
import com.example.pharmacyinventory.dto.PurchaseDto;
import com.example.pharmacyinventory.service.PurchaseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/purchases")
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER')")
public class PurchaseController {
    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    public PurchaseDto create(@Valid @RequestBody PurchaseCreateDto dto) {
        return purchaseService.create(dto);
    }

    @GetMapping
    public List<PurchaseDto> getAll() {
        return purchaseService.getAll();
    }
}
