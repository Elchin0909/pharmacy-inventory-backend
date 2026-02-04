package com.example.pharmacyinventory.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicineDto {
    private UUID id;

    @NotBlank
    private String name;

    @NotBlank
    private String manufacturer;

    @NotBlank
    private String category;

    private String barcode;
}
