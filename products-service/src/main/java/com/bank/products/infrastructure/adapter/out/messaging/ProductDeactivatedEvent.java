package com.bank.products.infrastructure.adapter.out.messaging;

import java.time.Instant;
import java.util.UUID;

public record ProductDeactivatedEvent(UUID eventId, String eventType, String productCode, Instant occurredAt) {
    public static ProductDeactivatedEvent of(String productCode) {
        return new ProductDeactivatedEvent(UUID.randomUUID(), "PRODUCT_DEACTIVATED", productCode, Instant.now());
    }
}