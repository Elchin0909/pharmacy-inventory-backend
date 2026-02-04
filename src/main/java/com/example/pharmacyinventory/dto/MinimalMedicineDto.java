package com.example.pharmacyinventory.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MinimalMedicineDto {
    private UUID id;
    private String name;
    private String category;
}
