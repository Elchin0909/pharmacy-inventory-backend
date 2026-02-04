package com.example.pharmacyinventory.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.pharmacyinventory.dto.AdminCreateUserDto;
import com.example.pharmacyinventory.dto.AdminResetPasswordDto;
import com.example.pharmacyinventory.dto.UserDto;
import com.example.pharmacyinventory.entity.UserAccount;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.repository.UserAccountRepository;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final UserAccountRepository userAccountRepository;
    private final PharmacyRepository pharmacyRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(
            UserAccountRepository userAccountRepository,
            PharmacyRepository pharmacyRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@Validated @RequestBody AdminCreateUserDto request) {
        String username = request.getUsername().trim();
        if (userAccountRepository.existsByUsernameIgnoreCase(username)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already exists");
        }

        var pharmacy = pharmacyRepository.findById(request.getPharmacyId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pharmacy not found"));

        UserAccount user = new UserAccount();
        user.setPharmacy(pharmacy);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.PHARMACY_USER);
        return toDto(userAccountRepository.save(user));
    }

    @GetMapping
    public java.util.List<UserDto> getAll() {
        return userAccountRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @PatchMapping("/{id}/password")
    public UserDto resetPassword(
            @PathVariable UUID id,
            @Validated @RequestBody AdminResetPasswordDto request
    ) {
        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        return toDto(userAccountRepository.save(user));
    }

    private UserDto toDto(UserAccount user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setPharmacyId(user.getPharmacy() == null ? null : user.getPharmacy().getId());
        return dto;
    }
}
