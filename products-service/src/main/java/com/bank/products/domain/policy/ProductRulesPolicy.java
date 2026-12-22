package com.bank.products.domain.policy;

import com.bank.products.domain.model.CurrencyCode;
import com.bank.products.domain.model.ProductType;
import com.bank.products.domain.exception.BusinessConflictException;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

public final class ProductRulesPolicy {

    private static final Set<ProductType> USD_ALLOWED_TYPES =
            EnumSet.of(ProductType.SAVINGS_ACCOUNT, ProductType.CDT);

    private ProductRulesPolicy() {}

    public static void validate(
            ProductType type,
            CurrencyCode currency,
            BigDecimal annualInterestRate,
            BigDecimal minOpeningAmount
    ) {
        if (annualInterestRate.compareTo(BigDecimal.ZERO) < 0
                || annualInterestRate.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessConflictException("La tasa de interés anual debe estar entre 0% y 100%");
        }
        if (minOpeningAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessConflictException("El monto mínimo de apertura no puede ser negativo");
        }
        if (currency == CurrencyCode.USD && !USD_ALLOWED_TYPES.contains(type)) {
            throw new BusinessConflictException(
                    "Los productos en USD solo pueden ser cuentas de ahorros o CDT"
            );
        }
    }
}