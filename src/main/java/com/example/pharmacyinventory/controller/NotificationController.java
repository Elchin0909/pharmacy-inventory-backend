package com.example.pharmacyinventory.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.NotificationDto;
import com.example.pharmacyinventory.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('PHARMACIST','PHARMACY_USER','PLATFORM_ADMIN')")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationDto> getAll() {
        return notificationService.getAllForCurrentPharmacy();
    }

    @PatchMapping("/{id}/read")
    public void markRead(@PathVariable UUID id) {
        notificationService.markRead(id);
    }
}
