package com.example.pharmacyinventory.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.Sale;

public interface SaleRepository extends JpaRepository<Sale, UUID> {
    List<Sale> findAllByPharmacyId(UUID pharmacyId);
}
