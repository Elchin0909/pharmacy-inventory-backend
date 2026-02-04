package com.example.pharmacyinventory.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleCreateDto {
    @Valid
    @NotEmpty
    private List<SaleItemCreateDto> items;
}
