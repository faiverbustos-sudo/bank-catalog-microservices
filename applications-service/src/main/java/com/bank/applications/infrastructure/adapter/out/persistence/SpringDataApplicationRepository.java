package com.bank.applications.infrastructure.adapter.out.persistence;

import com.bank.applications.domain.model.ApplicationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataApplicationRepository extends JpaRepository<ApplicationEntity, Long> {
    boolean existsByCustomerDocumentAndProductCodeAndStatus(
            String customerDocument, String productCode, ApplicationStatus status
    );
    List<ApplicationEntity> findByProductCodeAndStatus(String productCode, ApplicationStatus status);
}