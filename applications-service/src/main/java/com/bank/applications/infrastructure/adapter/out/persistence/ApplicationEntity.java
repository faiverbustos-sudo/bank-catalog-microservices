package com.bank.applications.infrastructure.adapter.out.persistence;

import com.bank.applications.domain.model.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "applications")
public class ApplicationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_document", nullable = false, length = 40)
    private String customerDocument;

    @Column(name = "product_code", nullable = false, length = 40)
    private String productCode;

    @Column(name = "initial_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal initialAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private CurrencyCode currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(name = "rejection_reason", length = 255)
    private String rejectionReason;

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

    public static ApplicationEntity fromDomain(Application a) {
        ApplicationEntity e = new ApplicationEntity();
        e.id = a.id();
        e.customerDocument = a.customerDocument();
        e.productCode = a.productCode();
        e.initialAmount = a.initialAmount();
        e.currency = a.currency();
        e.status = a.status();
        e.rejectionReason = a.rejectionReason();
        e.createdAt = a.createdAt();
        e.updatedAt = a.updatedAt();
        return e;
    }

    public Application toDomain() {
        return new Application(
                id, customerDocument, productCode, initialAmount, currency,
                status, rejectionReason, createdAt, updatedAt
        );
    }

    public String getCustomerDocument() {
        return customerDocument;
    }

    public String getProductCode() {
        return productCode;
    }

    public ApplicationStatus getStatus() {
        return status;
    }
}