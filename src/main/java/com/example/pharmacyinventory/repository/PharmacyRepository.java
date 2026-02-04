package com.example.pharmacyinventory.repository;

import java.util.UUID;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.Pharmacy;

public interface PharmacyRepository extends JpaRepository<Pharmacy, UUID> {
    @Cacheable(cacheNames = "pharmaciesByCode", key = "#code")
    java.util.Optional<Pharmacy> findByCode(String code);

    java.util.Optional<Pharmacy> findByCodeIgnoreCase(String code);

    java.util.List<Pharmacy> findAllByOrderByCreatedAtDesc();
}
