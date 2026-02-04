package com.example.pharmacyinventory.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.pharmacyinventory.dto.LoginRequestDto;
import com.example.pharmacyinventory.dto.LoginResponseDto;
import com.example.pharmacyinventory.entity.UserAccount;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.repository.UserAccountRepository;
import com.example.pharmacyinventory.security.JwtService;
import com.example.pharmacyinventory.service.AuthService;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserAccountRepository userAccountRepository;
    private final PharmacyRepository pharmacyRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            UserAccountRepository userAccountRepository,
            PharmacyRepository pharmacyRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponseDto login(LoginRequestDto request) {
        String pharmacyCode = normalize(request.getPharmacyCode());
        String username = normalize(request.getUsername());

        UserAccount user;
        UUID pharmacyIdForToken = null;
        if (pharmacyCode == null) {
            user = userAccountRepository.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED, "Invalid credentials"
                    ));
            // Allow admins without pharmacyCode; allow pharmacy users if username is unique.
        } else {
            UUID resolvedPharmacyId = null;
            try {
                resolvedPharmacyId = resolvePharmacyId(pharmacyCode);
            } catch (ResponseStatusException ex) {
                resolvedPharmacyId = null;
            }
            pharmacyIdForToken = resolvedPharmacyId;
            if ("platform".equalsIgnoreCase(pharmacyCode)) {
                UserAccount platformUser = userAccountRepository.findByUsernameIgnoreCase(username)
                        .filter(account -> account.getRole() == UserRole.PLATFORM_ADMIN || account.getRole() == UserRole.ADMIN)
                        .orElse(null);
                if (platformUser != null) {
                    user = platformUser;
                } else if (resolvedPharmacyId != null) {
                    user = loadPharmacyUser(pharmacyCode, username);
                } else {
                    user = userAccountRepository.findByUsernameIgnoreCase(username)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
                }
            } else if (resolvedPharmacyId != null) {
                user = loadPharmacyUser(pharmacyCode, username);
            } else {
                user = userAccountRepository.findByUsernameIgnoreCase(username)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
            }
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        LoginResponseDto response = new LoginResponseDto();
        UUID pharmacyIdClaim = pharmacyIdForToken != null
                ? pharmacyIdForToken
                : (user.getPharmacy() == null ? null : user.getPharmacy().getId());
        response.setAccessToken(jwtService.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                pharmacyIdClaim
        ));
        return response;
    }

    private UserAccount loadPharmacyUser(String pharmacyCode, String username) {
        var pharmacy = pharmacyRepository.findByCodeIgnoreCase(pharmacyCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pharmacy not found"));

        return userAccountRepository.findByPharmacy_IdAndUsernameIgnoreCase(pharmacy.getId(), username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    }

    private UUID resolvePharmacyId(String pharmacyCode) {
        return pharmacyRepository.findByCodeIgnoreCase(pharmacyCode)
                .map(pharmacy -> pharmacy.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pharmacy not found"));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
