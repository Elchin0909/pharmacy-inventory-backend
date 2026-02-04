package com.example.pharmacyinventory.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {
    Optional<Supplier> findByIdAndPharmacyId(UUID id, UUID pharmacyId);

    List<Supplier> findAllByPharmacyId(UUID pharmacyId);
}
