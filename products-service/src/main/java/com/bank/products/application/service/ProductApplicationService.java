package com.bank.products.application.service;

import com.bank.products.application.port.in.*;
import com.bank.products.application.port.out.ProductEventPublisherPort;
import com.bank.products.application.port.out.ProductRepositoryPort;
import com.bank.products.domain.model.Product;
import com.bank.products.domain.model.ProductStatus;
import com.bank.products.domain.exception.BusinessConflictException;
import com.bank.products.domain.exception.ProductNotFoundException;
import com.bank.products.domain.policy.ProductRulesPolicy;

public class ProductApplicationService implements
        CreateProductUseCase,
        GetProductUseCase,
        ListProductsUseCase,
        UpdateProductUseCase,
        DeactivateProductUseCase {

    private final ProductRepositoryPort repositoryPort;
    private final ProductEventPublisherPort eventPublisherPort;

    public ProductApplicationService(
            ProductRepositoryPort repositoryPort,
            ProductEventPublisherPort eventPublisherPort
    ) {
        this.repositoryPort = repositoryPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    public Product create(CreateProductCommand cmd) {
        ProductRulesPolicy.validate(cmd.type(), cmd.currency(), cmd.annualInterestRate(), cmd.minOpeningAmount());
        String normalizedCode = cmd.code().trim().toUpperCase();
        if (repositoryPort.existsByCode(normalizedCode)) {
            throw new BusinessConflictException("Ya existe un producto con el código: " + normalizedCode);
        }
        Product product = Product.newActive(
                normalizedCode, cmd.name().trim(), cmd.type(), cmd.description(),
                cmd.annualInterestRate(), cmd.minOpeningAmount(), cmd.currency()
        );
        return repositoryPort.save(product);
    }

    @Override
    public Product update(String code, UpdateProductCommand cmd) {
        Product existing = repositoryPort.findByCode(code)
                .orElseThrow(() -> new ProductNotFoundException("Producto no encontrado: " + code));
        if (existing.isInactive()) {
            throw new BusinessConflictException("El producto está inactivo y no puede actualizarse hasta reactivarse");
        }
        if (!existing.code().equalsIgnoreCase(cmd.code())) {
            throw new BusinessConflictException("El código del producto es único y no se puede modificar");
        }
        ProductRulesPolicy.validate(cmd.type(), cmd.currency(), cmd.annualInterestRate(), cmd.minOpeningAmount());
        Product updated = existing.withDetails(
                cmd.name().trim(), cmd.type(), cmd.description(),
                cmd.annualInterestRate(), cmd.minOpeningAmount(), cmd.currency(), cmd.status()
        );
        return repositoryPort.save(updated);
    }

    @Override
    public Product deactivate(String code) {
        Product existing = repositoryPort.findByCode(code)
                .orElseThrow(() -> new ProductNotFoundException("Producto no encontrado: " + code));
        if (existing.status() != ProductStatus.INACTIVE) {
            Product saved = repositoryPort.save(existing.markInactive());
            eventPublisherPort.publishProductDeactivated(saved.code());
            return saved;
        }
        return existing;
    }

    @Override
    public Product getByCode(String code) {
        return repositoryPort.findByCode(code)
                .orElseThrow(() -> new ProductNotFoundException("Producto no encontrado: " + code));
    }

    @Override
    public ProductRepositoryPort.PageResult<Product> list(ListProductsQuery query) {
        return repositoryPort.findAll(
                query.type(), query.status(), query.currency(),
                query.minRate(), query.maxRate(), query.page(), query.size()
        );
    }
}