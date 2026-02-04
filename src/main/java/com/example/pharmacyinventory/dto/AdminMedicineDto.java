package com.example.pharmacyinventory.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminMedicineDto {
    private UUID id;
    private String name;
    private String manufacturer;
    private String category;
    private UUID pharmacyId;
    private String pharmacyName;
}
