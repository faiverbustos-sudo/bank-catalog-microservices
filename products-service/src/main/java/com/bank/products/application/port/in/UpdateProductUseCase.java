package com.bank.products.application.port.in;

import com.bank.products.domain.model.*;
import java.math.BigDecimal;

public interface UpdateProductUseCase {
    Product update(String code, UpdateProductCommand command);

    record UpdateProductCommand(
            String code, String name, ProductType type, String description,
            BigDecimal annualInterestRate, BigDecimal minOpeningAmount,
            CurrencyCode currency, ProductStatus status
    ) {}
}