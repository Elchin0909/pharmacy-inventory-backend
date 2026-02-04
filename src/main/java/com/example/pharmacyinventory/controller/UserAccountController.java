package com.example.pharmacyinventory.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pharmacyinventory.dto.UserCreateDto;
import com.example.pharmacyinventory.dto.UserDto;
import com.example.pharmacyinventory.service.UserAccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/platform/users")
@org.springframework.security.access.prepost.PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class UserAccountController {
    private final UserAccountService userAccountService;

    public UserAccountController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @PostMapping
    public UserDto create(@Valid @RequestBody UserCreateDto dto) {
        return userAccountService.createForPharmacy(dto);
    }
}
