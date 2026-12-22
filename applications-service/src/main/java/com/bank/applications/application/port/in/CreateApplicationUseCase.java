package com.bank.applications.application.port.in;

import com.bank.applications.domain.model.Application;
import com.bank.applications.domain.model.CurrencyCode;
import java.math.BigDecimal;

public interface CreateApplicationUseCase {
    Application create(CreateApplicationCommand command);

    record CreateApplicationCommand(
            String customerDocument,
            String productCode,
            BigDecimal initialAmount,
            CurrencyCode currency
    ) {}
}