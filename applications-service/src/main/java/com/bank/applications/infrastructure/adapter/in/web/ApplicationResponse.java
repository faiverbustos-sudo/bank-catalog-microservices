package com.bank.applications.infrastructure.adapter.in.web;

import com.bank.applications.domain.model.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ApplicationResponse(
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
    public static ApplicationResponse fromDomain(Application a) {
        return new ApplicationResponse(
                a.id(), a.customerDocument(), a.productCode(), a.initialAmount(),
                a.currency(), a.status(), a.rejectionReason(), a.createdAt(), a.updatedAt()
        );
    }
}