package com.bank.products.application.port.out;

import com.bank.products.domain.model.CurrencyCode;
import com.bank.products.domain.model.Product;
import com.bank.products.domain.model.ProductStatus;
import com.bank.products.domain.model.ProductType;
import java.math.BigDecimal;
import java.util.Optional;

public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findByCode(String code);
    boolean existsByCode(String code);
    PageResult<Product> findAll(
            ProductType type,
            ProductStatus status,
            CurrencyCode currency,
            BigDecimal minRate,
            BigDecimal maxRate,
            int page,
            int size
    );

    record PageResult<T>(java.util.List<T> content, int page, int size, long totalElements, int totalPages) {}
}