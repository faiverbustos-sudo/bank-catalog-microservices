package com.bank.applications.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.bank.applications.application.port.in.CreateApplicationUseCase.CreateApplicationCommand;
import com.bank.applications.application.port.out.*;
import com.bank.applications.domain.exception.*;
import com.bank.applications.domain.model.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepositoryPort repositoryPort;

    @Mock
    private ProductCatalogPort productCatalogPort;

    @Mock
    private ProcessedEventPort processedEventPort;

    private ApplicationService service;

    @BeforeEach
    void setUp() {
        service = new ApplicationService(repositoryPort, productCatalogPort, processedEventPort);
    }

    @Test
    void shouldCreatePendingApplicationWhenValid() {
        CreateApplicationCommand cmd = new CreateApplicationCommand(
                "123456", "ah-01", BigDecimal.valueOf(500), CurrencyCode.COP
        );
        when(repositoryPort.existsByCustomerDocumentAndProductCodeAndStatus(
                "123456", "AH-01", ApplicationStatus.PENDING
        )).thenReturn(false);
        when(productCatalogPort.findByCode("AH-01")).thenReturn(Optional.of(
                new ProductSnapshot("AH-01", "ACTIVE", CurrencyCode.COP, BigDecimal.valueOf(100))
        ));
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Application saved = service.create(cmd);

        assertEquals(ApplicationStatus.PENDING, saved.status());
        assertNull(saved.rejectionReason());
    }

    @Test
    void shouldRejectWhenCurrencyDoesNotMatch() {
        CreateApplicationCommand cmd = new CreateApplicationCommand(
                "123456", "AH-01", BigDecimal.valueOf(500), CurrencyCode.USD
        );
        when(repositoryPort.existsByCustomerDocumentAndProductCodeAndStatus(
                "123456", "AH-01", ApplicationStatus.PENDING
        )).thenReturn(false);
        when(productCatalogPort.findByCode("AH-01")).thenReturn(Optional.of(
                new ProductSnapshot("AH-01", "ACTIVE", CurrencyCode.COP, BigDecimal.valueOf(100))
        ));
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Application saved = service.create(cmd);

        assertEquals(ApplicationStatus.REJECTED, saved.status());
        assertNotNull(saved.rejectionReason());
    }

    @Test
    void shouldBlockDuplicatePendingApplication() {
        CreateApplicationCommand cmd = new CreateApplicationCommand(
                "123456", "AH-01", BigDecimal.valueOf(500), CurrencyCode.COP
        );
        when(repositoryPort.existsByCustomerDocumentAndProductCodeAndStatus(
                "123456", "AH-01", ApplicationStatus.PENDING
        )).thenReturn(true);

        assertThrows(BusinessConflictException.class, () -> service.create(cmd));
        verify(productCatalogPort, never()).findByCode(any());
    }

    @Test
    void shouldPropagateUnavailableWhenProductsServiceIsDown() {
        CreateApplicationCommand cmd = new CreateApplicationCommand(
                "123456", "AH-01", BigDecimal.valueOf(500), CurrencyCode.COP
        );
        when(repositoryPort.existsByCustomerDocumentAndProductCodeAndStatus(
                "123456", "AH-01", ApplicationStatus.PENDING
        )).thenReturn(false);
        when(productCatalogPort.findByCode("AH-01"))
                .thenThrow(new ProductServiceUnavailableException("Caído", new RuntimeException()));

        assertThrows(ProductServiceUnavailableException.class, () -> service.create(cmd));
    }

    @Test
    void shouldRejectPendingApplicationsOnProductDeactivatedEvent() {
        UUID eventId = UUID.randomUUID();
        Application pending = new Application(
                10L, "123456", "AH-01", BigDecimal.valueOf(500), CurrencyCode.COP,
                ApplicationStatus.PENDING, null, OffsetDateTime.now(), OffsetDateTime.now()
        );
        when(processedEventPort.alreadyProcessed(eventId)).thenReturn(false);
        when(repositoryPort.findByProductCodeAndStatus("AH-01", ApplicationStatus.PENDING))
                .thenReturn(List.of(pending));

        int rejectedCount = service.handle(eventId, "ah-01");

        assertEquals(1, rejectedCount);
        verify(repositoryPort).saveAll(argThat(list ->
                list.size() == 1 && list.get(0).status() == ApplicationStatus.REJECTED
        ));
        verify(processedEventPort).markProcessed(eventId, "PRODUCT_DEACTIVATED");
    }

    @Test
    void shouldIgnoreDuplicateEventId() {
        UUID eventId = UUID.randomUUID();
        when(processedEventPort.alreadyProcessed(eventId)).thenReturn(true);

        int rejectedCount = service.handle(eventId, "AH-01");

        assertEquals(0, rejectedCount);
        verify(repositoryPort, never()).findByProductCodeAndStatus(any(), any());
    }
}