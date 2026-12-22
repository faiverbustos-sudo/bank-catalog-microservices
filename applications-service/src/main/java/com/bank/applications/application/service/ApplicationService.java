package com.bank.applications.application.service;

import com.bank.applications.application.port.in.*;
import com.bank.applications.application.port.out.*;
import com.bank.applications.domain.exception.*;
import com.bank.applications.domain.model.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class ApplicationService implements
        CreateApplicationUseCase,
        GetApplicationUseCase,
        ListApplicationsUseCase,
        ApproveApplicationUseCase,
        HandleProductDeactivatedUseCase {

    private final ApplicationRepositoryPort repositoryPort;
    private final ProductCatalogPort productCatalogPort;
    private final ProcessedEventPort processedEventPort;

    public ApplicationService(
            ApplicationRepositoryPort repositoryPort,
            ProductCatalogPort productCatalogPort,
            ProcessedEventPort processedEventPort
    ) {
        this.repositoryPort = repositoryPort;
        this.productCatalogPort = productCatalogPort;
        this.processedEventPort = processedEventPort;
    }

    @Override
    public Application create(CreateApplicationCommand cmd) {
        String doc = cmd.customerDocument().trim();
        String code = cmd.productCode().trim().toUpperCase();

        if (cmd.initialAmount() == null || cmd.initialAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessConflictException("El monto inicial debe ser mayor que cero");
        }

        if (repositoryPort.existsByCustomerDocumentAndProductCodeAndStatus(
                doc, code, ApplicationStatus.PENDING
        )) {
            throw new BusinessConflictException(
                    "Ya existe una solicitud PENDIENTE para el cliente y producto indicados"
            );
        }

        ProductSnapshot product = productCatalogPort.findByCode(code)
                .orElseThrow(() -> new ApplicationNotFoundException("Producto no encontrado: " + code));

        if (!product.isActive()) {
            return repositoryPort.save(Application.rejected(
                    doc, code, cmd.initialAmount(), cmd.currency(), "Producto inactivo"
            ));
        }

        if (product.currency() != cmd.currency()) {
            return repositoryPort.save(Application.rejected(
                    doc, code, cmd.initialAmount(), cmd.currency(),
                    "La moneda de la solicitud no coincide con la del producto"
            ));
        }

        if (cmd.initialAmount().compareTo(product.minOpeningAmount()) < 0) {
            return repositoryPort.save(Application.rejected(
                    doc, code, cmd.initialAmount(), cmd.currency(),
                    "El monto inicial es inferior al mínimo de apertura del producto"
            ));
        }

        return repositoryPort.save(Application.pending(doc, code, cmd.initialAmount(), cmd.currency()));
    }

    @Override
    public Application getById(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Solicitud no encontrada: " + id));
    }

    @Override
    public List<Application> list(String customerDocument, String productCode, ApplicationStatus status) {
        return repositoryPort.findAll(customerDocument, productCode, status);
    }

    @Override
    public Application approve(Long id) {
        Application app = repositoryPort.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Solicitud no encontrada: " + id));

        if (app.status() != ApplicationStatus.PENDING) {
            throw new BusinessConflictException(
                    "Solo se pueden aprobar solicitudes en estado PENDING"
            );
        }
        return repositoryPort.save(app.approve());
    }

    @Override
    public int handle(UUID eventId, String productCode) {
        if (eventId != null && processedEventPort.alreadyProcessed(eventId)) {
            return 0;
        }

        String normalizedCode = productCode.trim().toUpperCase();
        List<Application> pendingApps = repositoryPort.findByProductCodeAndStatus(
                normalizedCode, ApplicationStatus.PENDING
        );

        List<Application> rejectedApps = pendingApps.stream()
                .map(app -> app.reject("Producto desactivado"))
                .toList();

        if (!rejectedApps.isEmpty()) {
            repositoryPort.saveAll(rejectedApps);
        }

        if (eventId != null) {
            processedEventPort.markProcessed(eventId, "PRODUCT_DEACTIVATED");
        }
        return rejectedApps.size();
    }
}