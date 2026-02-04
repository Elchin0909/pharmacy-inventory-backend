package com.example.pharmacyinventory.service;

import com.example.pharmacyinventory.dto.LoginRequestDto;
import com.example.pharmacyinventory.dto.LoginResponseDto;

public interface AuthService {
    LoginResponseDto login(LoginRequestDto request);
}
