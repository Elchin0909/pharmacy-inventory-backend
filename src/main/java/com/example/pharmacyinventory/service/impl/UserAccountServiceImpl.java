package com.example.pharmacyinventory.service.impl;

import org.springframework.stereotype.Service;

import com.example.pharmacyinventory.dto.UserCreateDto;
import com.example.pharmacyinventory.dto.UserDto;
import com.example.pharmacyinventory.service.UserAccountService;

@Service
public class UserAccountServiceImpl implements UserAccountService {
    @Override
    public UserDto createForPharmacy(UserCreateDto dto) {
        return null;
    }
}
