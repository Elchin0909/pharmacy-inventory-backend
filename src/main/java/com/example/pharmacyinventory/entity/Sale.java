package com.example.pharmacyinventory.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sales", indexes = {
        @jakarta.persistence.Index(name = "idx_sales_pharmacy_id", columnList = "pharmacy_id")
})
@Getter
@Setter
public class Sale {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(name = "pharmacy_id", nullable = false)
    private UUID pharmacyId;

    @Column(name = "sold_at", nullable = false)
    private Instant soldAt;

    @Column(name = "sold_by", nullable = false)
    private UUID soldBy;
}
