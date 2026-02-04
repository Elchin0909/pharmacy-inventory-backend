package com.example.pharmacyinventory.dto;

import jakarta.validation.constraints.NotBlank;

public class AdminResetPasswordDto {
    @NotBlank
    private String newPassword;

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
