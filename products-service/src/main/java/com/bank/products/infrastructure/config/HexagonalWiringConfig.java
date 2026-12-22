package com.bank.products.infrastructure.config;

import com.bank.products.application.port.out.*;
import com.bank.products.application.service.ProductApplicationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HexagonalWiringConfig {

    @Bean
    public ProductApplicationService productApplicationService(
            ProductRepositoryPort repositoryPort,
            ProductEventPublisherPort eventPublisherPort
    ) {
        return new ProductApplicationService(repositoryPort, eventPublisherPort);
    }
}