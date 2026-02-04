package com.example.pharmacyinventory.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.pharmacyinventory.dto.SupplierDto;
import com.example.pharmacyinventory.entity.Supplier;
import com.example.pharmacyinventory.repository.SupplierRepository;
import com.example.pharmacyinventory.security.CurrentUser;
import com.example.pharmacyinventory.service.SupplierService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SupplierServiceImpl implements SupplierService {
    private final SupplierRepository supplierRepository;

    public SupplierServiceImpl(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Override
    public SupplierDto create(SupplierDto dto) {
        UUID pharmacyId = requirePharmacyId();
        Supplier supplier = new Supplier();
        supplier.setPharmacyId(pharmacyId);
        applyDto(supplier, dto);
        Supplier saved = supplierRepository.save(supplier);
        return toDto(saved);
    }

    @Override
    public SupplierDto getById(UUID id) {
        UUID pharmacyId = requirePharmacyId();
        Supplier supplier = supplierRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found"));
        return toDto(supplier);
    }

    @Override
    public List<SupplierDto> getAll() {
        UUID pharmacyId = requirePharmacyId();
        return supplierRepository.findAllByPharmacyId(pharmacyId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public SupplierDto update(UUID id, SupplierDto dto) {
        UUID pharmacyId = requirePharmacyId();
        Supplier supplier = supplierRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found"));
        applyDto(supplier, dto);
        Supplier saved = supplierRepository.save(supplier);
        return toDto(saved);
    }

    @Override
    public void delete(UUID id) {
        UUID pharmacyId = requirePharmacyId();
        Supplier supplier = supplierRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found"));
        supplierRepository.delete(supplier);
    }

    private void applyDto(Supplier supplier, SupplierDto dto) {
        supplier.setName(dto.getName());
        supplier.setPhone(dto.getPhone());
        supplier.setAddress(dto.getAddress());
    }

    private SupplierDto toDto(Supplier supplier) {
        SupplierDto dto = new SupplierDto();
        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setPhone(supplier.getPhone());
        dto.setAddress(supplier.getAddress());
        return dto;
    }

    private UUID requirePharmacyId() {
        UUID pharmacyId = CurrentUser.pharmacyId();
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pharmacy context required");
        }
        return pharmacyId;
    }
}
