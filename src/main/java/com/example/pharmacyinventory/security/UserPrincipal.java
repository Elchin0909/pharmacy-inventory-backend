package com.example.pharmacyinventory.security;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.pharmacyinventory.entity.UserRole;

public class UserPrincipal implements UserDetails {
    private final UUID userId;
    private final UUID pharmacyId;
    private final UserRole role;
    private final String username;

    public UserPrincipal(UUID userId, UUID pharmacyId, UserRole role, String username) {
        this.userId = userId;
        this.pharmacyId = pharmacyId;
        this.role = role;
        this.username = username;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getPharmacyId() {
        return pharmacyId;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
