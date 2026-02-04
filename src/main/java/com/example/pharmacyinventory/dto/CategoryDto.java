package com.example.pharmacyinventory.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryDto {
    private UUID id;

    @NotBlank
    private String name;
}
