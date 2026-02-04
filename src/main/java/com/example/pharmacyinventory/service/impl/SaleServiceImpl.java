package com.example.pharmacyinventory.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.pharmacyinventory.dto.SaleCreateDto;
import com.example.pharmacyinventory.dto.SaleDto;
import com.example.pharmacyinventory.dto.SaleItemCreateDto;
import com.example.pharmacyinventory.dto.SaleItemDto;
import com.example.pharmacyinventory.entity.Medicine;
import com.example.pharmacyinventory.entity.MedicineBatch;
import com.example.pharmacyinventory.entity.Sale;
import com.example.pharmacyinventory.entity.SaleItem;
import com.example.pharmacyinventory.entity.StockMovement;
import com.example.pharmacyinventory.entity.StockMovementType;
import com.example.pharmacyinventory.entity.StockReferenceType;
import com.example.pharmacyinventory.repository.MedicineBatchRepository;
import com.example.pharmacyinventory.repository.MedicineRepository;
import com.example.pharmacyinventory.repository.SaleItemRepository;
import com.example.pharmacyinventory.repository.SaleRepository;
import com.example.pharmacyinventory.repository.StockMovementRepository;
import com.example.pharmacyinventory.security.CurrentUser;
import com.example.pharmacyinventory.service.SaleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SaleServiceImpl implements SaleService {
    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final StockMovementRepository stockMovementRepository;

    public SaleServiceImpl(
            SaleRepository saleRepository,
            SaleItemRepository saleItemRepository,
            MedicineRepository medicineRepository,
            MedicineBatchRepository medicineBatchRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.medicineRepository = medicineRepository;
        this.medicineBatchRepository = medicineBatchRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    @Override
    public SaleDto create(SaleCreateDto dto) {
        UUID pharmacyId = requirePharmacyId();
        UUID userId = CurrentUser.userId();
        Instant soldAt = Instant.now();

        Sale sale = new Sale();
        sale.setPharmacyId(pharmacyId);
        sale.setSoldBy(userId);
        sale.setSoldAt(soldAt);
        sale = saleRepository.save(sale);

        List<SaleItem> items = new ArrayList<>();
        for (SaleItemCreateDto itemDto : dto.getItems()) {
            items.addAll(fulfillItem(sale, itemDto));
        }
        saleItemRepository.saveAll(items);

        return toDto(sale, items);
    }

    @Override
    public List<SaleDto> getAll() {
        UUID pharmacyId = requirePharmacyId();
        return saleRepository.findAllByPharmacyId(pharmacyId).stream()
                .map(sale -> {
                    List<SaleItem> items = saleItemRepository
                            .findAllBySale_IdAndSale_PharmacyId(sale.getId(), pharmacyId);
                    return toDto(sale, items);
                })
                .toList();
    }

    private List<SaleItem> fulfillItem(Sale sale, SaleItemCreateDto itemDto) {
        UUID pharmacyId = sale.getPharmacyId();
        Medicine medicine = medicineRepository
                .findByIdAndPharmacyId(itemDto.getMedicineId(), pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found"));

        List<MedicineBatch> batches = medicineBatchRepository.findAvailableBatchesForSale(
                pharmacyId,
                medicine.getId(),
                LocalDate.now()
        );

        int remaining = itemDto.getQuantity();
        int available = batches.stream().mapToInt(MedicineBatch::getQuantityRemaining).sum();
        if (available < remaining) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        List<SaleItem> items = new ArrayList<>();
        for (MedicineBatch batch : batches) {
            if (remaining <= 0) {
                break;
            }
            int take = Math.min(batch.getQuantityRemaining(), remaining);
            if (take <= 0) {
                continue;
            }
            batch.setQuantityRemaining(batch.getQuantityRemaining() - take);
            medicineBatchRepository.save(batch);

            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setMedicine(medicine);
            item.setBatch(batch);
            item.setQuantity(take);
            item.setSalePrice(itemDto.getSalePrice());
            items.add(item);

            StockMovement movement = new StockMovement();
            movement.setPharmacyId(pharmacyId);
            movement.setType(StockMovementType.OUT);
            movement.setMedicine(medicine);
            movement.setBatch(batch);
            movement.setQuantity(take);
            movement.setUnitPrice(itemDto.getSalePrice());
            movement.setReferenceType(StockReferenceType.SALE);
            movement.setReferenceId(sale.getId());
            movement.setCreatedBy(sale.getSoldBy());
            stockMovementRepository.save(movement);

            remaining -= take;
        }

        return items;
    }

    private SaleDto toDto(Sale sale, List<SaleItem> items) {
        SaleDto dto = new SaleDto();
        dto.setId(sale.getId());
        dto.setSoldAt(sale.getSoldAt());
        dto.setSoldBy(sale.getSoldBy());
        dto.setItems(items.stream().map(this::toItemDto).toList());
        return dto;
    }

    private SaleItemDto toItemDto(SaleItem item) {
        SaleItemDto dto = new SaleItemDto();
        dto.setId(item.getId());
        dto.setMedicineId(item.getMedicine().getId());
        dto.setBatchId(item.getBatch().getId());
        dto.setQuantity(item.getQuantity());
        dto.setSalePrice(item.getSalePrice());
        return dto;
    }

    private UUID requirePharmacyId() {
        UUID pharmacyId = CurrentUser.pharmacyId();
        if (pharmacyId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pharmacy context required");
        }
        return pharmacyId;
    }
}
