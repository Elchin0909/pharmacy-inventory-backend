package com.example.pharmacyinventory.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.pharmacyinventory.entity.NotificationSeverity;
import com.example.pharmacyinventory.entity.NotificationType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationDto {
    private UUID id;
    private UUID medicineId;
    private UUID batchId;
    private NotificationType type;
    private String message;
    private NotificationSeverity severity;
    private Instant createdAt;
    private boolean isRead;
}
