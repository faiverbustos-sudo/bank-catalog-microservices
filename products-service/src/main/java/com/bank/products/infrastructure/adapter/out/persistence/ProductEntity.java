package com.bank.products.infrastructure.adapter.out.persistence;

import com.bank.products.domain.model.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "products")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProductType type;

    @Column(length = 500)
    private String description;

    @Column(name = "annual_interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestRate;

    @Column(name = "min_opening_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal minOpeningAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private CurrencyCode currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public static ProductEntity fromDomain(Product p) {
        ProductEntity e = new ProductEntity();
        e.id = p.id();
        e.code = p.code();
        e.name = p.name();
        e.type = p.type();
        e.description = p.description();
        e.annualInterestRate = p.annualInterestRate();
        e.minOpeningAmount = p.minOpeningAmount();
        e.currency = p.currency();
        e.status = p.status();
        e.createdAt = p.createdAt();
        e.updatedAt = p.updatedAt();
        return e;
    }

    public Product toDomain() {
        return new Product(
                id, code, name, type, description,
                annualInterestRate, minOpeningAmount, currency,
                status, createdAt, updatedAt
        );
    }
}