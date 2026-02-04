package com.example.pharmacyinventory.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.PurchaseItem;

public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, UUID> {
    List<PurchaseItem> findAllByPurchase_IdAndPurchase_PharmacyId(UUID purchaseId, UUID pharmacyId);
}
