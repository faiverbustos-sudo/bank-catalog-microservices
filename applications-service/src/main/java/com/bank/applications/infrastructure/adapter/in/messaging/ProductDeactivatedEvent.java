package com.bank.applications.infrastructure.adapter.in.messaging;

import java.time.Instant;
import java.util.UUID;

public record ProductDeactivatedEvent(
        UUID eventId,
        String eventType,
        String productCode,
        Instant occurredAt
) {}