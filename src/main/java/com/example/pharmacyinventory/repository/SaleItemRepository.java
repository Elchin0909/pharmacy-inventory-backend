package com.example.pharmacyinventory.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.SaleItem;

public interface SaleItemRepository extends JpaRepository<SaleItem, UUID> {
    List<SaleItem> findAllBySale_IdAndSale_PharmacyId(UUID saleId, UUID pharmacyId);
}
