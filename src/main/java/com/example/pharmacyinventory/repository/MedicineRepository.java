package com.example.pharmacyinventory.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.Medicine;

public interface MedicineRepository extends JpaRepository<Medicine, UUID> {
    Optional<Medicine> findByIdAndPharmacyId(UUID id, UUID pharmacyId);

    List<Medicine> findAllByPharmacyId(UUID pharmacyId);
}
