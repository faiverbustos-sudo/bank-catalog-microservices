package com.bank.applications.application.port.out;

import com.bank.applications.domain.model.ProductSnapshot;
import java.util.Optional;

public interface ProductCatalogPort {
    Optional<ProductSnapshot> findByCode(String productCode);
}