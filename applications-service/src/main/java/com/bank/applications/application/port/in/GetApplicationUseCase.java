package com.bank.applications.application.port.in;

import com.bank.applications.domain.model.Application;

public interface GetApplicationUseCase {
    Application getById(Long id);
}