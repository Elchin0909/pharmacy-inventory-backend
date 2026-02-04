package com.example.pharmacyinventory.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {
    List<Purchase> findAllByPharmacyId(UUID pharmacyId);
}
