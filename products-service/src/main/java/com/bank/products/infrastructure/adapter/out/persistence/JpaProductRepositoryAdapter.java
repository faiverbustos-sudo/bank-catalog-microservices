package com.bank.products.infrastructure.adapter.out.persistence;

import com.bank.products.application.port.out.ProductRepositoryPort;
import com.bank.products.domain.model.*;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class JpaProductRepositoryAdapter implements ProductRepositoryPort {

    private final SpringDataProductRepository repository;

    public JpaProductRepositoryAdapter(SpringDataProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Product save(Product product) {
        return repository.save(ProductEntity.fromDomain(product)).toDomain();
    }

    @Override
    public Optional<Product> findByCode(String code) {
        return repository.findByCode(code).map(ProductEntity::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return repository.existsByCode(code);
    }

    @Override
    public PageResult<Product> findAll(
            ProductType type, ProductStatus status, CurrencyCode currency,
            BigDecimal minRate, BigDecimal maxRate, int page, int size
    ) {
        Page<ProductEntity> result = repository.findAll(
                ProductSpecifications.withFilters(type, status, currency, minRate, maxRate),
                PageRequest.of(page, size, Sort.by("code").ascending())
        );
        return new PageResult<>(
                result.getContent().stream().map(ProductEntity::toDomain).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}