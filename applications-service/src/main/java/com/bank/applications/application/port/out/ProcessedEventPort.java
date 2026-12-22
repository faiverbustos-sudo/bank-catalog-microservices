package com.bank.applications.application.port.out;

import java.util.UUID;

public interface ProcessedEventPort {
    boolean alreadyProcessed(UUID eventId);
    void markProcessed(UUID eventId, String eventType);
}