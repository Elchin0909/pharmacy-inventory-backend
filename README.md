# Pharmacy Inventory Backend

REST API for managing pharmacies: medicines, stock batches, purchases from suppliers and sales.

## Features

- **Pharmacies and users.** Admins manage pharmacies and staff accounts; each pharmacist works with their own pharmacy.
- **Medicines and categories** with a shared catalogue managed by admins.
- **Batches.** Stock is tracked per batch with quantity and expiry date.
- **Purchases and suppliers.** Incoming stock is recorded against suppliers.
- **Sales** reduce stock from the right batches.
- **Dashboard and notifications** with expired and expiring-soon batch stats.
- **Security.** JWT authentication with role-based access (platform admin, pharmacy admin, pharmacy user).

## Tech stack

Java 21 · Spring Boot 3.3 · Spring Security · JWT · Spring Data JPA · PostgreSQL · Spring Cache · Maven

## Run locally

```bash
# PostgreSQL must be running; set the connection in src/main/resources/application.yml
mvn spring-boot:run
```
