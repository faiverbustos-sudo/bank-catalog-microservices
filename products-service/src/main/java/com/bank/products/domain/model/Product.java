package com.bank.products.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Product(
        Long id,
        String code,
        String name,
        ProductType type,
        String description,
        BigDecimal annualInterestRate,
        BigDecimal minOpeningAmount,
        CurrencyCode currency,
        ProductStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static Product newActive(
            String code,
            String name,
            ProductType type,
            String description,
            BigDecimal annualInterestRate,
            BigDecimal minOpeningAmount,
            CurrencyCode currency
    ) {
        return new Product(
                null, code, name, type, description,
                annualInterestRate, minOpeningAmount, currency,
                ProductStatus.ACTIVE, null, null
        );
    }

    public boolean isInactive() {
        return status == ProductStatus.INACTIVE;
    }

    public Product withDetails(
            String name,
            ProductType type,
            String description,
            BigDecimal annualInterestRate,
            BigDecimal minOpeningAmount,
            CurrencyCode currency,
            ProductStatus nextStatus
    ) {
        return new Product(
                id, code, name, type, description,
                annualInterestRate, minOpeningAmount, currency,
                nextStatus != null ? nextStatus : status,
                createdAt, updatedAt
        );
    }

    public Product markInactive() {
        return new Product(
                id, code, name, type, description,
                annualInterestRate, minOpeningAmount, currency,
                ProductStatus.INACTIVE, createdAt, updatedAt
        );
    }
}
