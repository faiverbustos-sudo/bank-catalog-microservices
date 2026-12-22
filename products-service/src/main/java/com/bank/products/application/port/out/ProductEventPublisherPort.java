package com.bank.products.application.port.out;

public interface ProductEventPublisherPort {
    void publishProductDeactivated(String productCode);
}