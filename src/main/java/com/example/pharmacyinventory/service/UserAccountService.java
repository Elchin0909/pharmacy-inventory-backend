package com.example.pharmacyinventory.service;

import com.example.pharmacyinventory.dto.UserCreateDto;
import com.example.pharmacyinventory.dto.UserDto;

public interface UserAccountService {
    UserDto createForPharmacy(UserCreateDto dto);
}
