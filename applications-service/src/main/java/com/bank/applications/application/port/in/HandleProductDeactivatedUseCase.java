package com.bank.applications.application.port.in;

import java.util.UUID;

public interface HandleProductDeactivatedUseCase {
    int handle(UUID eventId, String productCode);
}