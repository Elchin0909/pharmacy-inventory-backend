package com.example.pharmacyinventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("com.example")
@EnableJpaRepositories("com.example")
@EnableCaching
public class PharmacyInventoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(PharmacyInventoryApplication.class, args);
    }
}
