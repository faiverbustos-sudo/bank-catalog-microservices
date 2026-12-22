package com.bank.products.application.port.in;

import com.bank.products.application.port.out.ProductRepositoryPort.PageResult;
import com.bank.products.domain.model.*;
import java.math.BigDecimal;

public interface ListProductsUseCase {
    PageResult<Product> list(ListProductsQuery query);

    record ListProductsQuery(
            ProductType type, ProductStatus status, CurrencyCode currency,
            BigDecimal minRate, BigDecimal maxRate, int page, int size
    ) {}
}