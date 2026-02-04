package com.example.pharmacyinventory;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.example.pharmacyinventory.dto.LoginRequestDto;
import com.example.pharmacyinventory.entity.Pharmacy;
import com.example.pharmacyinventory.entity.UserAccount;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.repository.UserAccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @BeforeEach
    void setUp() {
        userAccountRepository.deleteAll();
        pharmacyRepository.deleteAll();

        Pharmacy platform = new Pharmacy();
        platform.setCode("platform");
        platform.setName("Platform");
        platform.setAddress("N/A");
        platform.setPhone("N/A");
        pharmacyRepository.save(platform);

        UserAccount admin = new UserAccount();
        admin.setUsername("root");
        admin.setPasswordHash(passwordEncoder.encode("root123"));
        admin.setRole(UserRole.PLATFORM_ADMIN);
        admin.setPharmacy(null);
        userAccountRepository.save(admin);

        Pharmacy pharmacy = new Pharmacy();
        pharmacy.setCode("pharm1");
        pharmacy.setName("Pharmacy One");
        pharmacy.setAddress("Addr");
        pharmacy.setPhone("123");
        pharmacyRepository.save(pharmacy);

        UserAccount pharmacist = new UserAccount();
        pharmacist.setUsername("alice");
        pharmacist.setPasswordHash(passwordEncoder.encode("pass123"));
        pharmacist.setRole(UserRole.PHARMACIST);
        pharmacist.setPharmacy(pharmacy);
        userAccountRepository.save(pharmacist);
    }

    @Test
    void platformAdminLoginWithPlatformCodeShouldSucceed() throws Exception {
        LoginRequestDto request = new LoginRequestDto();
        request.setPharmacyCode("platform");
        request.setUsername("root");
        request.setPassword("root123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void pharmacistLoginWithoutPharmacyCodeShouldFail() throws Exception {
        LoginRequestDto request = new LoginRequestDto();
        request.setUsername("alice");
        request.setPassword("pass123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
