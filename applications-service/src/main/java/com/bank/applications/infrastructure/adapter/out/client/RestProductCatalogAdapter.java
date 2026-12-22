package com.bank.applications.infrastructure.adapter.out.client;

import com.bank.applications.application.port.out.ProductCatalogPort;
import com.bank.applications.domain.exception.ProductServiceUnavailableException;
import com.bank.applications.domain.model.ProductSnapshot;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RestProductCatalogAdapter implements ProductCatalogPort {

    private final RestClient restClient;

    public RestProductCatalogAdapter(RestClient productsRestClient) {
        this.restClient = productsRestClient;
    }

    @Override
    public Optional<ProductSnapshot> findByCode(String productCode) {
        try {
            ProductSnapshot response = restClient.get()
                    .uri("/api/v1/products/{code}", productCode)
                    .retrieve()
                    .body(ProductSnapshot.class);
            return Optional.ofNullable(response);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw new ProductServiceUnavailableException("Error consultando catálogo de productos", ex);
        } catch (RestClientException ex) {
            throw new ProductServiceUnavailableException("Servicio de productos no disponible", ex);
        }
    }
}