package com.example.pharmacyinventory.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.pharmacyinventory.entity.MedicineBatch;

public interface MedicineBatchRepository extends JpaRepository<MedicineBatch, UUID> {
    @Query("""
            select b from MedicineBatch b
            where b.medicine.id = :medicineId
              and b.pharmacyId = :pharmacyId
              and b.quantityRemaining > 0
            order by b.expiryDate asc
            """)
    List<MedicineBatch> findNonEmptyBatchesByMedicine(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("medicineId") UUID medicineId
    );

    @Query("""
            select b from MedicineBatch b
            where b.pharmacyId = :pharmacyId
              and b.expiryDate < :today
            """)
    List<MedicineBatch> findExpiredBatches(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("today") LocalDate today
    );

    @Query("""
            select b from MedicineBatch b
            where b.pharmacyId = :pharmacyId
              and b.expiryDate >= :today
              and b.expiryDate <= :endDate
            """)
    List<MedicineBatch> findExpiringSoonBatches(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("today") LocalDate today,
            @Param("endDate") LocalDate endDate
    );

    MedicineBatch findByPharmacyIdAndMedicine_IdAndBatchNumberAndExpiryDate(
            UUID pharmacyId,
            UUID medicineId,
            String batchNumber,
            LocalDate expiryDate
    );

    @Query("""
            select b from MedicineBatch b
            where b.pharmacyId = :pharmacyId
              and b.medicine.id = :medicineId
              and b.quantityRemaining > 0
              and b.expiryDate >= :today
            order by b.expiryDate asc
            """)
    List<MedicineBatch> findAvailableBatchesForSale(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("medicineId") UUID medicineId,
            @Param("today") LocalDate today
    );

    @Query("""
            select coalesce(sum(b.quantityRemaining), 0) from MedicineBatch b
            where b.pharmacyId = :pharmacyId
            """)
    long sumCurrentStock(@Param("pharmacyId") UUID pharmacyId);

    @Query("""
            select count(b) from MedicineBatch b
            where b.pharmacyId = :pharmacyId
              and b.expiryDate < :today
              and b.quantityRemaining > 0
            """)
    long countExpiredWithRemaining(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("today") LocalDate today
    );

    @Query("""
            select count(b) from MedicineBatch b
            where b.pharmacyId = :pharmacyId
              and b.expiryDate >= :today
              and b.expiryDate <= :endDate
              and b.quantityRemaining > 0
            """)
    long countExpiringSoonWithRemaining(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("today") LocalDate today,
            @Param("endDate") LocalDate endDate
    );

    List<MedicineBatch> findAllByPharmacyId(UUID pharmacyId);

    List<MedicineBatch> findAllByPharmacyIdAndMedicine_Id(UUID pharmacyId, UUID medicineId);

    @Query("""
            select distinct b.pharmacyId from MedicineBatch b
            where b.quantityRemaining > 0
            """)
    List<UUID> findDistinctPharmacyIdsWithRemaining();

    @Query("""
            select b.medicine.id, b.purchasePrice
            from MedicineBatch b
            where b.pharmacyId = :pharmacyId
              and b.medicine.id in :medicineIds
              and b.receivedAt = (
                select max(b2.receivedAt)
                from MedicineBatch b2
                where b2.pharmacyId = :pharmacyId
                  and b2.medicine.id = b.medicine.id
              )
            """)
    List<Object[]> findLatestPurchasePrices(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("medicineIds") List<UUID> medicineIds
    );
}
