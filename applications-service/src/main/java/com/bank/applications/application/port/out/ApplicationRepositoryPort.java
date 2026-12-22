package com.bank.applications.application.port.out;

import com.bank.applications.domain.model.Application;
import com.bank.applications.domain.model.ApplicationStatus;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepositoryPort {
    Application save(Application application);
    Optional<Application> findById(Long id);
    boolean existsByCustomerDocumentAndProductCodeAndStatus(
            String customerDocument, String productCode, ApplicationStatus status
    );
    List<Application> findAll(String customerDocument, String productCode, ApplicationStatus status);
    List<Application> findByProductCodeAndStatus(String productCode, ApplicationStatus status);
    void saveAll(List<Application> applications);
}