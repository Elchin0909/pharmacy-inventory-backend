package com.example.pharmacyinventory.repository;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface DashboardMetricsRepository extends Repository<com.example.pharmacyinventory.entity.MedicineBatch, UUID> {
    interface DashboardMetricsProjection {
        long getTotalIn();
        long getTotalOut();
        long getCurrentStock();
        long getExpiredCount();
        long getExpiringSoonCount();
    }

    @Query(value = """
            select
              coalesce((select sum(m.quantity) from app.stock_movements m where m.pharmacy_id = :pharmacyId and m.type = 'IN'), 0) as totalIn,
              coalesce((select sum(m.quantity) from app.stock_movements m where m.pharmacy_id = :pharmacyId and m.type = 'OUT'), 0) as totalOut,
              coalesce((select sum(b.quantity_remaining) from app.medicine_batches b where b.pharmacy_id = :pharmacyId), 0) as currentStock,
              coalesce((select count(*) from app.medicine_batches b where b.pharmacy_id = :pharmacyId and b.expiry_date < :today and b.quantity_remaining > 0), 0) as expiredCount,
              coalesce((select count(*) from app.medicine_batches b where b.pharmacy_id = :pharmacyId and b.expiry_date between :today and :soon and b.quantity_remaining > 0), 0) as expiringSoonCount
            """, nativeQuery = true)
    DashboardMetricsProjection fetchMetrics(
            @Param("pharmacyId") UUID pharmacyId,
            @Param("today") LocalDate today,
            @Param("soon") LocalDate soon
    );
}
