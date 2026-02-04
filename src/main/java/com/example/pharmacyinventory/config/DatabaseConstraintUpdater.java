package com.example.pharmacyinventory.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConstraintUpdater implements CommandLineRunner {
    private final JdbcTemplate jdbcTemplate;

    public DatabaseConstraintUpdater(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        // Ensure role constraint includes ADMIN and PHARMACY_USER.
        jdbcTemplate.execute("ALTER TABLE app.users DROP CONSTRAINT IF EXISTS users_role_check");
        jdbcTemplate.execute(
                "ALTER TABLE app.users ADD CONSTRAINT users_role_check " +
                        "CHECK (role in ('ADMIN','PHARMACY_USER','PLATFORM_ADMIN','PHARMACIST','CASHIER'))"
        );
    }
}
