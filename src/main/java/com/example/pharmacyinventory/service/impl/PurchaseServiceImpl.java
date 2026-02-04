package com.example.pharmacyinventory.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.pharmacyinventory.dto.PurchaseCreateDto;
import com.example.pharmacyinventory.dto.PurchaseDto;
import com.example.pharmacyinventory.dto.PurchaseItemCreateDto;
import com.example.pharmacyinventory.dto.PurchaseItemDto;
import com.example.pharmacyinventory.entity.Medicine;
import com.example.pharmacyinventory.entity.MedicineBatch;
import com.example.pharmacyinventory.entity.Purchase;
import com.example.pharmacyinventory.entity.PurchaseItem;
import com.example.pharmacyinventory.entity.StockMovement;
import com.example.pharmacyinventory.entity.StockMovementType;
import com.example.pharmacyinventory.entity.StockReferenceType;
import com.example.pharmacyinventory.entity.Supplier;
import com.example.pharmacyinventory.repository.MedicineBatchRepository;
import com.example.pharmacyinventory.repository.MedicineRepository;
import com.example.pharmacyinventory.repository.PurchaseItemRepository;
import com.example.pharmacyinventory.repository.PurchaseRepository;
import com.example.pharmacyinventory.repository.StockMovementRepository;
import com.example.pharmacyinventory.repository.SupplierRepository;
import com.example.pharmacyinventory.security.CurrentUser;
import com.example.pharmacyinventory.service.PurchaseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PurchaseServiceImpl implements PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final PurchaseItemRepository purchaseItemRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final SupplierRepository supplierRepository;
    private final StockMovementRepository stockMovementRepository;

    public PurchaseServiceImpl(
            PurchaseRepository purchaseRepository,
            PurchaseItemRepository purchaseItemRepository,
            MedicineRepository medicineRepository,
            MedicineBatchRepository medicineBatchRepository,
            SupplierRepository supplierRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.purchaseRepository = purchaseRepository;
        this.purchaseItemRepository = purchaseItemRepository;
        this.medicineRepository = medicineRepository;
        this.medicineBatchRepository = medicineBatchRepository;
        this.supplierRepository = supplierRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    @Override
    public PurchaseDto create(PurchaseCreateDto dto) {
        UUID pharmacyId = requirePharmacyId();
        UUID userId = CurrentUser.userId();
        Supplier supplier = loadSupplier(dto, pharmacyId);

        Purchase purchase = new Purchase();
        purchase.setPharmacyId(pharmacyId);
        purchase.setSupplier(supplier);
        purchase.setCreatedBy(userId);
        purchase = purchaseRepository.save(purchase);

        Purchase finalPurchase = purchase;
        List<PurchaseItem> items = dto.getItems().stream()
                .map(itemDto -> createItemAndStock(finalPurchase, supplier, itemDto))
                .toList();

        purchaseItemRepository.saveAll(items);

        return toDto(purchase, items);
    }

    @Override
    public List<PurchaseDto> getAll() {
        UUID pharmacyId = requirePharmacyId();
        return purchaseRepository.findAllByPharmacyId(pharmacyId).stream()
                .map(purchase -> {
                    List<PurchaseItem> items = purchaseItemRepository
                            .findAllByPurchase_IdAndPurchase_PharmacyId(purchase.getId(), pharmacyId);
                    return toDto(purchase, items);
                })
                .toList();
    }

    private PurchaseItem createItemAndStock(Purchase purchase, Supplier supplier, PurchaseItemCreateDto itemDto) {
        UUID pharmacyId = purchase.getPharmacyId();
        Medicine medicine = medicineRepository
                .findByIdAndPharmacyId(itemDto.getMedicineId(), pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found"));

        MedicineBatch batch = medicineBatchRepository
                .findByPharmacyIdAndMedicine_IdAndBatchNumberAndExpiryDate(
                        pharmacyId,
                        medicine.getId(),
                        itemDto.getBatchNumber(),
                        itemDto.getExpiryDate()
                );

        if (batch == null) {
            batch = new MedicineBatch();
            batch.setPharmacyId(pharmacyId);
            batch.setMedicine(medicine);
            batch.setSupplier(supplier);
            batch.setBatchNumber(itemDto.getBatchNumber());
            batch.setExpiryDate(itemDto.getExpiryDate());
            batch.setPurchasePrice(itemDto.getPurchasePrice());
            batch.setQuantityReceived(itemDto.getQuantity());
            batch.setQuantityRemaining(itemDto.getQuantity());
            batch.setReceivedAt(Instant.now());
        } else {
            batch.setQuantityReceived(batch.getQuantityReceived() + itemDto.getQuantity());
            batch.setQuantityRemaining(batch.getQuantityRemaining() + itemDto.getQuantity());
        }
        batch = medicineBatchRepository.save(batch);

        PurchaseItem item = new PurchaseItem();
        item.setPurchase(purchase);
        item.setMedicine(medicine);
        item.setBatch(batch);
        item.setQuantity(itemDto.getQuantity());
        item.setPurchasePrice(itemDto.getPurchasePrice());
        item.setExpiryDate(itemDto.getExpiryDate());
        item.setBatchNumber(itemDto.getBatchNumber());

        StockMovement movement = new StockMovement();
        movement.setPharmacyId(pharmacyId);
        movement.setType(StockMovementType.IN);
        movement.setMedicine(medicine);
        movement.setBatch(batch);
        movement.setQuantity(itemDto.getQuantity());
        movement.setUnitPrice(itemDto.getPurchasePrice());
        movement.setReferenceType(StockReferenceType.PURCHASE);
        movement.setReferenceId(purchase.getId());
        movement.setCreatedBy(purchase.getCreatedBy());
        stockMovementRepository.save(movement);

        return item;
    }

    private Supplier loadSupplier(PurchaseCreateDto dto, UUID pharmacyId) {
        if (dto.getSupplierId() == null) {
            return null;
        }
        return supplierRepository.findByIdAndPharmacyId(dto.getSupplierId(), pharmacyId)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found"));
    }

    private PurchaseDto toDto(Purchase purchase, List<PurchaseItem> items) {
        PurchaseDto dto = new PurchaseDto();
        dto.setId(purchase.getId());
        dto.setSupplierId(purchase.getSupplier() == null ? null : purchase.getSupplier().getId());
        dto.setCreatedAt(purchase.getCreatedAt());
        dto.setCreatedBy(purchase.getCreatedBy());
        dto.setItems(items.stream().map(this::toItemDto).toList());
        return dto;
    }

    private PurchaseItemDto toItemDto(PurchaseItem item) {
        PurchaseItemDto dto = new PurchaseItemDto();
        dto.setId(item.getId());
        dto.setMedicineId(item.getMedicine().getId());
        dto.setBatchId(item.getBatch().getId());
        dto.setQuantity(item.getQuantity());
        dto.setPurchasePrice(item.getPurchasePrice());
        dto.setExpiryDate(item.getExpiryDate());
        dto.setBatchNumber(item.getBatchNumber());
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
