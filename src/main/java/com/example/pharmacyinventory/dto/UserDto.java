package com.example.pharmacyinventory.dto;

import java.util.UUID;

import com.example.pharmacyinventory.entity.UserRole;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDto {
    private UUID id;
    private UUID pharmacyId;
    private String username;
    private UserRole role;
}
