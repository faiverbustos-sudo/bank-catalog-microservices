package com.bank.products.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.bank.products.application.port.in.CreateProductUseCase.CreateProductCommand;
import com.bank.products.application.port.in.UpdateProductUseCase.UpdateProductCommand;
import com.bank.products.application.port.out.ProductEventPublisherPort;
import com.bank.products.application.port.out.ProductRepositoryPort;
import com.bank.products.domain.exception.BusinessConflictException;
import com.bank.products.domain.exception.ProductNotFoundException;
import com.bank.products.domain.model.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductApplicationServiceTest {

    @Mock
    private ProductRepositoryPort repositoryPort;

    @Mock
    private ProductEventPublisherPort eventPublisherPort;

    private ProductApplicationService service;

    @BeforeEach
    void setUp() {
        service = new ProductApplicationService(repositoryPort, eventPublisherPort);
    }

    @Test
    void shouldCreateActiveProductAndNormalizeCode() {
        CreateProductCommand cmd = new CreateProductCommand(
                " ah-01 ", "Cuenta Ahorros", ProductType.SAVINGS_ACCOUNT, "Base",
                BigDecimal.valueOf(5.5), BigDecimal.valueOf(100), CurrencyCode.USD, null
        );
        when(repositoryPort.existsByCode("AH-01")).thenReturn(false);
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Product created = service.create(cmd);

        assertEquals("AH-01", created.code());
        assertEquals(ProductStatus.ACTIVE, created.status());
        verify(repositoryPort).save(any());
    }

    @Test
    void shouldRejectUsdProductWhenTypeIsNotSavingsOrCdt() {
        CreateProductCommand cmd = new CreateProductCommand(
                "TC-USD", "Tarjeta USD", ProductType.CREDIT_CARD, "No permitida",
                BigDecimal.valueOf(18), BigDecimal.valueOf(500), CurrencyCode.USD, ProductStatus.ACTIVE
        );

        assertThrows(BusinessConflictException.class, () -> service.create(cmd));
        verify(repositoryPort, never()).save(any());
    }

    @Test
    void shouldRejectInvalidInterestRate() {
        CreateProductCommand cmd = new CreateProductCommand(
                "CDT-01", "CDT", ProductType.CDT, "Tasa invalida",
                BigDecimal.valueOf(120), BigDecimal.valueOf(1000), CurrencyCode.COP, ProductStatus.ACTIVE
        );

        assertThrows(BusinessConflictException.class, () -> service.create(cmd));
    }

    @Test
    void shouldBlockUpdateWhenProductIsInactive() {
        Product inactive = new Product(
                1L, "AH-01", "Cuenta", ProductType.SAVINGS_ACCOUNT, "Desc",
                BigDecimal.valueOf(4), BigDecimal.valueOf(100), CurrencyCode.COP,
                ProductStatus.INACTIVE, OffsetDateTime.now(), OffsetDateTime.now()
        );
        when(repositoryPort.findByCode("AH-01")).thenReturn(Optional.of(inactive));

        UpdateProductCommand cmd = new UpdateProductCommand(
                "AH-01", "Nuevo Nombre", ProductType.SAVINGS_ACCOUNT, "Desc",
                BigDecimal.valueOf(5), BigDecimal.valueOf(100), CurrencyCode.COP, ProductStatus.ACTIVE
        );

        assertThrows(BusinessConflictException.class, () -> service.update("AH-01", cmd));
        verify(repositoryPort, never()).save(any());
    }

    @Test
    void shouldDeactivateOnceAndPublishEvent() {
        Product active = new Product(
                1L, "AH-01", "Cuenta", ProductType.SAVINGS_ACCOUNT, "Desc",
                BigDecimal.valueOf(4), BigDecimal.valueOf(100), CurrencyCode.COP,
                ProductStatus.ACTIVE, OffsetDateTime.now(), OffsetDateTime.now()
        );
        when(repositoryPort.findByCode("AH-01")).thenReturn(Optional.of(active));
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.deactivate("AH-01");

        assertEquals(ProductStatus.INACTIVE, result.status());
        verify(eventPublisherPort).publishProductDeactivated("AH-01");
    }

    @Test
    void shouldThrowNotFoundWhenCodeDoesNotExist() {
        when(repositoryPort.findByCode("NO-EXISTE")).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.getByCode("NO-EXISTE"));
    }
}