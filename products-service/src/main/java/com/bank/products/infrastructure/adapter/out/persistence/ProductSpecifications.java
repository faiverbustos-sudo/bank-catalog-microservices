package com.bank.products.infrastructure.adapter.out.persistence;

import com.bank.products.domain.model.*;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecifications {
    private ProductSpecifications() {}

    public static Specification<ProductEntity> withFilters(
            ProductType type, ProductStatus status, CurrencyCode currency,
            BigDecimal minRate, BigDecimal maxRate
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (type != null) predicates.add(cb.equal(root.get("type"), type));
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (currency != null) predicates.add(cb.equal(root.get("currency"), currency));
            if (minRate != null) predicates.add(cb.greaterThanOrEqualTo(root.get("annualInterestRate"), minRate));
            if (maxRate != null) predicates.add(cb.lessThanOrEqualTo(root.get("annualInterestRate"), maxRate));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}