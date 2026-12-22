package com.bank.products.application.port.in;

import com.bank.products.domain.model.*;
import java.math.BigDecimal;

public interface CreateProductUseCase {
    Product create(CreateProductCommand command);

    record CreateProductCommand(
            String code, String name, ProductType type, String description,
            BigDecimal annualInterestRate, BigDecimal minOpeningAmount,
            CurrencyCode currency, ProductStatus status
    ) {}
}
