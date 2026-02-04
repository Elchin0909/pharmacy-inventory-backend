package com.example.pharmacyinventory.security;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.pharmacyinventory.entity.UserRole;

public final class CurrentUser {
    private CurrentUser() {
    }

    public static UUID userId() {
        return principal().getUserId();
    }

    public static UUID pharmacyId() {
        return principal().getPharmacyId();
    }

    public static UserRole role() {
        return principal().getRole();
    }

    private static UserPrincipal principal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal userPrincipal)) {
            throw new IllegalStateException("No authenticated user in context");
        }
        return userPrincipal;
    }
}
