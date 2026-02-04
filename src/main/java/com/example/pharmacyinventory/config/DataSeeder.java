package com.example.pharmacyinventory.config;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.pharmacyinventory.entity.Medicine;
import com.example.pharmacyinventory.entity.MedicineBatch;
import com.example.pharmacyinventory.entity.Notification;
import com.example.pharmacyinventory.entity.NotificationSeverity;
import com.example.pharmacyinventory.entity.NotificationType;
import com.example.pharmacyinventory.entity.Pharmacy;
import com.example.pharmacyinventory.entity.Category;
import com.example.pharmacyinventory.entity.UserAccount;
import com.example.pharmacyinventory.entity.UserRole;
import com.example.pharmacyinventory.repository.MedicineBatchRepository;
import com.example.pharmacyinventory.repository.MedicineRepository;
import com.example.pharmacyinventory.repository.NotificationRepository;
import com.example.pharmacyinventory.repository.PharmacyRepository;
import com.example.pharmacyinventory.repository.UserAccountRepository;
import com.example.pharmacyinventory.repository.CategoryRepository;

@Component
public class DataSeeder implements CommandLineRunner {
    private final PharmacyRepository pharmacyRepository;
    private final UserAccountRepository userAccountRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final NotificationRepository notificationRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            PharmacyRepository pharmacyRepository,
            UserAccountRepository userAccountRepository,
            MedicineRepository medicineRepository,
            MedicineBatchRepository medicineBatchRepository,
            NotificationRepository notificationRepository,
            CategoryRepository categoryRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.pharmacyRepository = pharmacyRepository;
        this.userAccountRepository = userAccountRepository;
        this.medicineRepository = medicineRepository;
        this.medicineBatchRepository = medicineBatchRepository;
        this.notificationRepository = notificationRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Pharmacy platformPharmacy = pharmacyRepository.findByCode("platform")
                .orElseGet(() -> {
                    Pharmacy pharmacy = new Pharmacy();
                    pharmacy.setCode("platform");
                    pharmacy.setName("Platform");
                    pharmacy.setAddress("N/A");
                    pharmacy.setPhone("N/A");
                    return pharmacyRepository.save(pharmacy);
                });

        userAccountRepository.findByUsername("root")
                .filter(user -> user.getRole() == UserRole.PLATFORM_ADMIN)
                .orElseGet(() -> {
                    UserAccount user = new UserAccount();
                    user.setPharmacy(null);
                    user.setUsername("root");
                    user.setPasswordHash(passwordEncoder.encode("root123"));
                    user.setRole(UserRole.PLATFORM_ADMIN);
                    return userAccountRepository.save(user);
                });

        if (!userAccountRepository.existsByUsernameIgnoreCase("Elchin")) {
            UserAccount admin = new UserAccount();
            admin.setPharmacy(null);
            admin.setUsername("Elchin");
            admin.setPasswordHash(passwordEncoder.encode("Elchin0505"));
            admin.setRole(UserRole.ADMIN);
            userAccountRepository.save(admin);
        }

        String[] defaultCategories = new String[] {
                "Og'riq qoldiruvchi",
                "Antibiotik",
                "Yallig'lanishga qarshi",
                "Allergiyaga qarshi",
                "Vitaminlar",
                "Minerallar",
                "Shamollash va gripp",
                "Yo'tal va tomoq",
                "Burun tomchilari",
                "Qon bosim",
                "Yurak dorilari",
                "Qandli diabet",
                "Oshqozon-ichak",
                "Jigar va o‘t yo‘llari",
                "Buyrak va siydik yo‘llari",
                "Asab tizimi",
                "Tinchlantiruvchi",
                "Uyqusizlikka qarshi",
                "Gormonal",
                "Onkologiya",
                "Antiseptik",
                "Yaraga surtma",
                "Kuyishga qarshi",
                "Ko‘z tomchilari",
                "Quloq tomchilari",
                "Teri kasalliklari",
                "Zamburug'ga qarshi",
                "Parazitga qarshi",
                "Ich ketishga qarshi",
                "Kabziyatga qarshi",
                "Isitma tushiruvchi",
                "Antiviral",
                "Antipiretik",
                "Immunitet",
                "Bolalar dorilari",
                "Ayollar salomatligi",
                "Erkaklar salomatligi",
                "Homiladorlik",
                "Reabilitatsiya",
                "Jarrohlikdan keyin",
                "Stomatologiya",
                "Dermatologiya",
                "Oftalmologiya",
                "LOR",
                "Endokrinologiya",
                "Nevrologiya",
                "Ortopediya",
                "Revmatologiya",
                "Ginekologiya",
                "Urologiya",
                "Pediatriya",
                "Akusherlik",
                "Onkologik yordam",
                "Qon ivish",
                "Gemoglobin oshirish",
                "Anemiya",
                "Gepatoprotektor",
                "Probiotik",
                "Prebiotik",
                "Antatsid",
                "Spazmga qarshi",
                "Bronxolitik",
                "Mukolitik",
                "Antidiarreya",
                "Enterosorbent",
                "Antioksidant",
                "Sedativ",
                "Trankvilizator",
                "Antidepressant",
                "Antipsixotik",
                "Osteoporoz",
                "Bo'g'im og'rig'i",
                "Mushak og'rig'i",
                "Vitamin C",
                "Vitamin D",
                "Vitamin B kompleksi",
                "Omega-3",
                "Sport qo‘shimchalari",
                "Infuzion eritmalar",
                "Inyeksiya dori",
                "Krem va gel",
                "Sirop",
                "Shamchalar",
                "Tomchi",
                "Sprey",
                "Kapsula",
                "Tabletkalar",
                "Antikoagulyant",
                "Antiplatelet",
                "Laksativ",
                "Diuretik",
                "Antigistamin",
                "Diabet monitoring",
                "Teri gigiyenasi",
                "Og'iz gigiyenasi",
                "Ko'z parvarishi",
                "Burun parvarishi",
                "Quloq parvarishi",
                "Sovuq urish",
                "Issiq urish",
                "Energiya oshirish",
                "Tana vaznini kamaytirish",
                "Tana vaznini oshirish",
                "Detoks"
        };
        for (String name : defaultCategories) {
            if (!categoryRepository.existsByNameIgnoreCase(name)) {
                Category category = new Category();
                category.setName(name);
                categoryRepository.save(category);
            }
        }

        if (medicineRepository.count() == 0) {
            Medicine paracetamol = new Medicine();
            paracetamol.setPharmacyId(platformPharmacy.getId());
            paracetamol.setName("Paracetamol");
            paracetamol.setManufacturer("Acme Labs");
            paracetamol.setCategory("Pain Relief");
            paracetamol.setBarcode("PARA-100");
            paracetamol = medicineRepository.save(paracetamol);

            Medicine ibuprofen = new Medicine();
            ibuprofen.setPharmacyId(platformPharmacy.getId());
            ibuprofen.setName("Ibuprofen");
            ibuprofen.setManufacturer("Wellness Pharma");
            ibuprofen.setCategory("Pain Relief");
            ibuprofen.setBarcode("IBU-200");
            ibuprofen = medicineRepository.save(ibuprofen);

            MedicineBatch batch1 = new MedicineBatch();
            batch1.setPharmacyId(platformPharmacy.getId());
            batch1.setMedicine(paracetamol);
            batch1.setBatchNumber("PARA-2025-A");
            batch1.setExpiryDate(LocalDate.now().plusMonths(8));
            batch1.setPurchasePrice(new BigDecimal("2.50"));
            batch1.setQuantityReceived(200);
            batch1.setQuantityRemaining(180);
            batch1.setReceivedAt(Instant.now().minusSeconds(86400L * 7));
            batch1 = medicineBatchRepository.save(batch1);

            MedicineBatch batch2 = new MedicineBatch();
            batch2.setPharmacyId(platformPharmacy.getId());
            batch2.setMedicine(ibuprofen);
            batch2.setBatchNumber("IBU-2025-B");
            batch2.setExpiryDate(LocalDate.now().plusMonths(4));
            batch2.setPurchasePrice(new BigDecimal("3.10"));
            batch2.setQuantityReceived(150);
            batch2.setQuantityRemaining(150);
            batch2.setReceivedAt(Instant.now().minusSeconds(86400L * 3));
            batch2 = medicineBatchRepository.save(batch2);

            if (notificationRepository.count() == 0) {
                Notification notification = new Notification();
                notification.setPharmacyId(platformPharmacy.getId());
                notification.setMedicineId(ibuprofen.getId());
                notification.setBatchId(batch2.getId());
                notification.setType(NotificationType.EXPIRING_SOON);
                notification.setSeverity(NotificationSeverity.WARN);
                notification.setMessage("Ibuprofen batch IBU-2025-B expires soon.");
                notification.setRead(false);
                notificationRepository.save(notification);
            }
        }
    }
}
