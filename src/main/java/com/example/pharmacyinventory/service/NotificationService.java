package com.example.pharmacyinventory.service;

import java.util.List;
import java.util.UUID;

import com.example.pharmacyinventory.dto.NotificationDto;

public interface NotificationService {
    List<NotificationDto> getAllForCurrentPharmacy();

    void markRead(UUID id);
}
