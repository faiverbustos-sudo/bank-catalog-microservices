package com.bank.products.infrastructure.adapter.in.web;

import com.bank.products.application.port.in.*;
import com.bank.products.application.port.in.ListProductsUseCase.ListProductsQuery;
import com.bank.products.application.port.out.ProductRepositoryPort.PageResult;
import com.bank.products.domain.model.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final ListProductsUseCase listProductsUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeactivateProductUseCase deactivateProductUseCase;

    public ProductController(
            CreateProductUseCase createProductUseCase,
            GetProductUseCase getProductUseCase,
            ListProductsUseCase listProductsUseCase,
            UpdateProductUseCase updateProductUseCase,
            DeactivateProductUseCase deactivateProductUseCase
    ) {
        this.createProductUseCase = createProductUseCase;
        this.getProductUseCase = getProductUseCase;
        this.listProductsUseCase = listProductsUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.deactivateProductUseCase = deactivateProductUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return ProductResponse.fromDomain(createProductUseCase.create(request.toCreateCommand()));
    }

    @GetMapping("/{code}")
    public ProductResponse getByCode(@PathVariable String code) {
        return ProductResponse.fromDomain(getProductUseCase.getByCode(code));
    }

    @GetMapping
    public PageResult<ProductResponse> list(
            @RequestParam(required = false) ProductType type,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) CurrencyCode currency,
            @RequestParam(required = false) BigDecimal minRate,
            @RequestParam(required = false) BigDecimal maxRate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResult<Product> res = listProductsUseCase.list(
                new ListProductsQuery(type, status, currency, minRate, maxRate, page, size)
        );
        return new PageResult<>(
                res.content().stream().map(ProductResponse::fromDomain).toList(),
                res.page(), res.size(), res.totalElements(), res.totalPages()
        );
    }

    @PutMapping("/{code}")
    public ProductResponse update(@PathVariable String code, @Valid @RequestBody ProductRequest request) {
        return ProductResponse.fromDomain(updateProductUseCase.update(code, request.toUpdateCommand()));
    }

    @PatchMapping("/{code}/deactivate")
    public ProductResponse deactivate(@PathVariable String code) {
        return ProductResponse.fromDomain(deactivateProductUseCase.deactivate(code));
    }
}
