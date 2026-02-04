package com.example.pharmacyinventory.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.pharmacyinventory.dto.NotificationDto;
import com.example.pharmacyinventory.entity.Notification;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.NotificationRepository;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.security.CurrentUser;
import com.example.pharmacyinventory.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final PharmacyRepository pharmacyRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            PharmacyRepository pharmacyRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.pharmacyRepository = pharmacyRepository;
    }

    @Override
    public List<NotificationDto> getAllForCurrentPharmacy() {
        UUID pharmacyId = resolvePharmacyIdForRead();
        if (pharmacyId == null) {
            return List.of();
        }
        return notificationRepository.findAllByPharmacyIdOrderByCreatedAtDesc(pharmacyId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public void markRead(UUID id) {
        UUID pharmacyId = requirePharmacyId();
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!pharmacyId.equals(notification.getPharmacyId())) {
            throw new IllegalArgumentException("Notification not found");
        }
        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    private NotificationDto toDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setMedicineId(notification.getMedicineId());
        dto.setBatchId(notification.getBatchId());
        dto.setType(notification.getType());
        dto.setMessage(notification.getMessage());
        dto.setSeverity(notification.getSeverity());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setRead(notification.isRead());
        return dto;
    }

    private UUID requirePharmacyId() {
        UUID pharmacyId = CurrentUser.pharmacyId();
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pharmacy context required");
        }
        return pharmacyId;
    }

    private UUID resolvePharmacyIdForRead() {
        UUID pharmacyId = CurrentUser.pharmacyId();
        UserRole role = CurrentUser.role();
        if (role == UserRole.PLATFORM_ADMIN || role == UserRole.ADMIN) {
            if (pharmacyId != null) {
                return pharmacyId;
            }
            return pharmacyRepository.findByCode("platform")
                    .map(pharmacy -> pharmacy.getId())
                    .orElse(null);
        }
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pharmacy context required");
        }
        return pharmacyId;
    }
}
