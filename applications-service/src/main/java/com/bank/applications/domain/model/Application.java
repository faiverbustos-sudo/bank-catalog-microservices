package com.bank.applications.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Application(
        Long id,
        String customerDocument,
        String productCode,
        BigDecimal initialAmount,
        CurrencyCode currency,
        ApplicationStatus status,
        String rejectionReason,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static Application pending(
            String customerDocument,
            String productCode,
            BigDecimal initialAmount,
            CurrencyCode currency
    ) {
        return new Application(
                null, customerDocument, productCode, initialAmount, currency,
                ApplicationStatus.PENDING, null, null, null
        );
    }

    public static Application rejected(
            String customerDocument,
            String productCode,
            BigDecimal initialAmount,
            CurrencyCode currency,
            String reason
    ) {
        return new Application(
                null, customerDocument, productCode, initialAmount, currency,
                ApplicationStatus.REJECTED, reason, null, null
        );
    }

    public Application approve() {
        return new Application(
                id, customerDocument, productCode, initialAmount, currency,
                ApplicationStatus.APPROVED, null, createdAt, updatedAt
        );
    }

    public Application reject(String reason) {
        return new Application(
                id, customerDocument, productCode, initialAmount, currency,
                ApplicationStatus.REJECTED, reason, createdAt, updatedAt
        );
    }
}