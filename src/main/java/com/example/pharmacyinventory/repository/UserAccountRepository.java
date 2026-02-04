package com.example.pharmacyinventory.repository;

import java.util.UUID;

import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pharmacyinventory.entity.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    @Cacheable(cacheNames = "usersByUsername", key = "#username")
    Optional<UserAccount> findByUsername(String username);
    Optional<UserAccount> findByUsernameIgnoreCase(String username);

    Optional<UserAccount> findByPharmacy_IdAndUsername(UUID pharmacyId, String username);
    Optional<UserAccount> findByPharmacy_IdAndUsernameIgnoreCase(UUID pharmacyId, String username);

    boolean existsByUsernameIgnoreCase(String username);

    java.util.List<UserAccount> findAllByOrderByCreatedAtDesc();
}
