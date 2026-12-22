package com.bank.applications.infrastructure.config;

import com.bank.applications.application.port.out.*;
import com.bank.applications.application.service.ApplicationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HexagonalWiringConfig {

    @Bean
    public ApplicationService applicationService(
            ApplicationRepositoryPort repositoryPort,
            ProductCatalogPort productCatalogPort,
            ProcessedEventPort processedEventPort
    ) {
        return new ApplicationService(repositoryPort, productCatalogPort, processedEventPort);
    }
}