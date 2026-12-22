package com.bank.applications.infrastructure.adapter.out.persistence;

import com.bank.applications.application.port.out.ApplicationRepositoryPort;
import com.bank.applications.domain.model.*;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaApplicationRepositoryAdapter implements ApplicationRepositoryPort {

    private final SpringDataApplicationRepository repository;

    public JpaApplicationRepositoryAdapter(SpringDataApplicationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Application save(Application application) {
        return repository.save(ApplicationEntity.fromDomain(application)).toDomain();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Application> findById(Long id) {
        return repository.findById(id).map(ApplicationEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCustomerDocumentAndProductCodeAndStatus(
            String customerDocument, String productCode, ApplicationStatus status
    ) {
        return repository.existsByCustomerDocumentAndProductCodeAndStatus(customerDocument, productCode, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Application> findAll(String customerDocument, String productCode, ApplicationStatus status) {
        return repository.findAll().stream()
                .filter(e -> customerDocument == null || e.getCustomerDocument().equalsIgnoreCase(customerDocument))
                .filter(e -> productCode == null || e.getProductCode().equalsIgnoreCase(productCode))
                .filter(e -> status == null || e.getStatus() == status)
                .map(ApplicationEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Application> findByProductCodeAndStatus(String productCode, ApplicationStatus status) {
        return repository.findByProductCodeAndStatus(productCode, status).stream()
                .map(ApplicationEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void saveAll(List<Application> applications) {
        repository.saveAll(applications.stream().map(ApplicationEntity::fromDomain).toList());
    }
}