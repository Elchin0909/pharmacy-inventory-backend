package com.example.pharmacyinventory.dto;

import jakarta.validation.constraints.NotBlank;

public class AdminCreatePharmacyDto {
    @NotBlank
    private String name;

    @NotBlank
    private String code;

    @NotBlank
    private String address;

    @NotBlank
    private String phone;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
