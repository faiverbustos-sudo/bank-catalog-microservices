package com.bank.products.infrastructure.adapter.in.web;

import com.bank.products.application.port.in.CreateProductUseCase.CreateProductCommand;
import com.bank.products.application.port.in.UpdateProductUseCase.UpdateProductCommand;
import com.bank.products.domain.model.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 40) String code,
        @NotBlank @Size(max = 120) String name,
        @NotNull ProductType type,
        @Size(max = 500) String description,
        @NotNull BigDecimal annualInterestRate,
        @NotNull BigDecimal minOpeningAmount,
        @NotNull CurrencyCode currency,
        ProductStatus status
) {
    public CreateProductCommand toCreateCommand() {
        return new CreateProductCommand(code, name, type, description, annualInterestRate, minOpeningAmount, currency, status);
    }

    public UpdateProductCommand toUpdateCommand() {
        return new UpdateProductCommand(code, name, type, description, annualInterestRate, minOpeningAmount, currency, status);
    }
}