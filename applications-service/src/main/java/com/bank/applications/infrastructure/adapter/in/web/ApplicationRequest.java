package com.bank.applications.infrastructure.adapter.in.web;

import com.bank.applications.application.port.in.CreateApplicationUseCase.CreateApplicationCommand;
import com.bank.applications.domain.model.CurrencyCode;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ApplicationRequest(
        @NotBlank @Size(max = 40) String customerDocument,
        @NotBlank @Size(max = 40) String productCode,
        @NotNull @DecimalMin("0.01") BigDecimal initialAmount,
        @NotNull CurrencyCode currency
) {
    public CreateApplicationCommand toCommand() {
        return new CreateApplicationCommand(customerDocument, productCode, initialAmount, currency);
    }
}