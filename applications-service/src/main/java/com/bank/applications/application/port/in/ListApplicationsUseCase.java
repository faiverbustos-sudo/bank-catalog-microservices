package com.bank.applications.application.port.in;

import com.bank.applications.domain.model.Application;
import com.bank.applications.domain.model.ApplicationStatus;
import java.util.List;

public interface ListApplicationsUseCase {
    List<Application> list(String customerDocument, String productCode, ApplicationStatus status);
}