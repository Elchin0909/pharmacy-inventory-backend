package com.example.pharmacyinventory.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.pharmacyinventory.dto.AdminCreatePharmacyDto;
import com.example.pharmacyinventory.entity.Pharmacy;
import com.example.pharmacyinventory.repository.PharmacyRepository;

@RestController
@RequestMapping("/api/admin/pharmacies")
public class AdminPharmacyController {
    private final PharmacyRepository pharmacyRepository;

    public AdminPharmacyController(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    @GetMapping
    public List<Pharmacy> getAll() {
        return pharmacyRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pharmacy create(@Validated @RequestBody AdminCreatePharmacyDto request) {
        String code = request.getCode().trim();
        pharmacyRepository.findByCodeIgnoreCase(code).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pharmacy code already exists");
        });

        Pharmacy pharmacy = new Pharmacy();
        pharmacy.setName(request.getName().trim());
        pharmacy.setCode(code);
        pharmacy.setAddress(request.getAddress().trim());
        pharmacy.setPhone(request.getPhone().trim());
        return pharmacyRepository.save(pharmacy);
    }
}
