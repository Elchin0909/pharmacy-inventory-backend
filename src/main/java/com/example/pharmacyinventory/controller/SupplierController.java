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

import com.example.pharmacyinventory.dto.SupplierDto;
import com.example.pharmacyinventory.service.SupplierService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/suppliers")
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER')")
public class SupplierController {
    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @PostMapping
    public SupplierDto create(@Valid @RequestBody SupplierDto dto) {
        return supplierService.create(dto);
    }

    @GetMapping("/{id}")
    public SupplierDto getById(@PathVariable UUID id) {
        return supplierService.getById(id);
    }

    @GetMapping
    public List<SupplierDto> getAll() {
        return supplierService.getAll();
    }

    @PutMapping("/{id}")
    public SupplierDto update(@PathVariable UUID id, @Valid @RequestBody SupplierDto dto) {
        return supplierService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        supplierService.delete(id);
    }
}
