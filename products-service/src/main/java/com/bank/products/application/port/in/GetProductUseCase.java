package com.bank.products.application.port.in;

import com.bank.products.domain.model.Product;

public interface GetProductUseCase {
    Product getByCode(String code);
}

