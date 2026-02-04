package com.example.pharmacyinventory.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.Notification;
import com.example.pharmacyinventory.entity.NotificationType;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findAllByPharmacyIdOrderByCreatedAtDesc(UUID pharmacyId);

    boolean existsByBatchIdAndTypeAndCreatedAtAfter(
            UUID batchId,
            NotificationType type,
            Instant after
    );
}
