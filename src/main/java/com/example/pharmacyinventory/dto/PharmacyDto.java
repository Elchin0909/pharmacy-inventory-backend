package com.example.pharmacyinventory.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PharmacyDto {
    private UUID id;

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    @NotBlank
    private String phone;
}
