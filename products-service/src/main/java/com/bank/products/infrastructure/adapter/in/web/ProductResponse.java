package com.bank.products.infrastructure.adapter.in.web;

import com.bank.products.domain.model.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductResponse(
        Long id, String code, String name, ProductType type, String description,
        BigDecimal annualInterestRate, BigDecimal minOpeningAmount,
        CurrencyCode currency, ProductStatus status,
        OffsetDateTime createdAt, OffsetDateTime updatedAt
) {
    public static ProductResponse fromDomain(Product p) {
        return new ProductResponse(
                p.id(), p.code(), p.name(), p.type(), p.description(),
                p.annualInterestRate(), p.minOpeningAmount(), p.currency(),
                p.status(), p.createdAt(), p.updatedAt()
        );
    }
}