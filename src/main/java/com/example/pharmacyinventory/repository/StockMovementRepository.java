package com.example.pharmacyinventory.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.pharmacyinventory.entity.StockMovement;
import com.example.pharmacyinventory.entity.StockMovementType;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {
    @Query("""
            select coalesce(sum(m.quantity), 0) from StockMovement m
            where m.pharmacyId = :pharmacyId
              and m.medicine.id = :medicineId
              and m.type = :type
              and m.createdAt between :start and :end
            """)
    long sumQuantityByTypeAndMedicineAndDateRange(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("medicineId") UUID medicineId,
            @Param("type") StockMovementType type,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    @Query("""
            select coalesce(sum(m.quantity), 0) from StockMovement m
            where m.pharmacyId = :pharmacyId
              and m.type = :type
            """)
    long sumQuantityByType(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("type") StockMovementType type
    );
}
