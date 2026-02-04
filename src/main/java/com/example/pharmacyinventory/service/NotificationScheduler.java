package com.example.pharmacyinventory.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.pharmacyinventory.entity.MedicineBatch;
import com.example.pharmacyinventory.entity.Notification;
import com.example.pharmacyinventory.entity.NotificationSeverity;
import com.example.pharmacyinventory.entity.NotificationType;
import com.example.pharmacyinventory.repository.MedicineBatchRepository;
import com.example.pharmacyinventory.repository.NotificationRepository;

@Component
public class NotificationScheduler {
    private final MedicineBatchRepository medicineBatchRepository;
    private final NotificationRepository notificationRepository;
    private final int expiringSoonDays;

    public NotificationScheduler(
            MedicineBatchRepository medicineBatchRepository,
            NotificationRepository notificationRepository,
            @Value("${expiry.alert.days:30}") int expiringSoonDays
    ) {
        this.medicineBatchRepository = medicineBatchRepository;
        this.notificationRepository = notificationRepository;
        this.expiringSoonDays = expiringSoonDays;
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void generateNotifications() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(expiringSoonDays);
        Instant duplicateWindow = Instant.now().minusSeconds(24 * 60 * 60);

        List<UUID> pharmacyIds = medicineBatchRepository.findDistinctPharmacyIdsWithRemaining();
        for (UUID pharmacyId : pharmacyIds) {
            List<MedicineBatch> expired = medicineBatchRepository.findExpiredBatches(pharmacyId, today);
            expired.stream()
                    .filter(batch -> !isDuplicate(batch.getId(), NotificationType.EXPIRED, duplicateWindow))
                    .forEach(batch -> notificationRepository.save(buildNotification(
                            pharmacyId,
                            batch,
                            NotificationType.EXPIRED,
                            NotificationSeverity.CRITICAL,
                            "Batch " + batch.getBatchNumber() + " is expired."
                    )));

            List<MedicineBatch> expiringSoon = medicineBatchRepository
                    .findExpiringSoonBatches(pharmacyId, today, endDate);
            expiringSoon.stream()
                    .filter(batch -> !isDuplicate(batch.getId(), NotificationType.EXPIRING_SOON, duplicateWindow))
                    .forEach(batch -> notificationRepository.save(buildNotification(
                            pharmacyId,
                            batch,
                            NotificationType.EXPIRING_SOON,
                            NotificationSeverity.WARN,
                            "Batch " + batch.getBatchNumber() + " is expiring soon."
                    )));
        }
    }

    private boolean isDuplicate(UUID batchId, NotificationType type, Instant duplicateWindow) {
        return notificationRepository.existsByBatchIdAndTypeAndCreatedAtAfter(batchId, type, duplicateWindow);
    }

    private Notification buildNotification(
            UUID pharmacyId,
            MedicineBatch batch,
            NotificationType type,
            NotificationSeverity severity,
            String message
    ) {
        Notification notification = new Notification();
        notification.setPharmacyId(pharmacyId);
        notification.setMedicineId(batch.getMedicine().getId());
        notification.setBatchId(batch.getId());
        notification.setType(type);
        notification.setSeverity(severity);
        notification.setMessage(message);
        notification.setRead(false);
        return notification;
    }
}
