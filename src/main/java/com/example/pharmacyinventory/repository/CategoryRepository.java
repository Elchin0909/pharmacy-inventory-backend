package com.example.pharmacyinventory.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    boolean existsByNameIgnoreCase(String name);

    java.util.List<Category> findAllByOrderByNameAsc();
}
