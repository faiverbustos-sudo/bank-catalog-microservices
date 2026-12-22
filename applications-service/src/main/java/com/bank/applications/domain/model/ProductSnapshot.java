package com.bank.applications.domain.model;

import java.math.BigDecimal;

public record ProductSnapshot(
        String code,
        String status,
        CurrencyCode currency,
        BigDecimal minOpeningAmount
) {
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }
}