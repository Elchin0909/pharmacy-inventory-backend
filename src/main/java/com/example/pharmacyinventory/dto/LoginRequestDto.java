package com.example.pharmacyinventory.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {
    private String pharmacyCode;

    @NotBlank
    private String username;

    @NotBlank
    private String password;
}
