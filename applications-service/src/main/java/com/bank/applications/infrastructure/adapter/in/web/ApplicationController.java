package com.bank.applications.infrastructure.adapter.in.web;

import com.bank.applications.application.port.in.*;
import com.bank.applications.domain.model.ApplicationStatus;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private final CreateApplicationUseCase createUseCase;
    private final GetApplicationUseCase getUseCase;
    private final ListApplicationsUseCase listUseCase;
    private final ApproveApplicationUseCase approveUseCase;

    public ApplicationController(
            CreateApplicationUseCase createUseCase,
            GetApplicationUseCase getUseCase,
            ListApplicationsUseCase listUseCase,
            ApproveApplicationUseCase approveUseCase
    ) {
        this.createUseCase = createUseCase;
        this.getUseCase = getUseCase;
        this.listUseCase = listUseCase;
        this.approveUseCase = approveUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(@Valid @RequestBody ApplicationRequest request) {
        return ApplicationResponse.fromDomain(createUseCase.create(request.toCommand()));
    }

    @GetMapping("/{id}")
    public ApplicationResponse getById(@PathVariable Long id) {
        return ApplicationResponse.fromDomain(getUseCase.getById(id));
    }

    @GetMapping
    public List<ApplicationResponse> list(
            @RequestParam(required = false) String customerDocument,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) ApplicationStatus status
    ) {
        return listUseCase.list(customerDocument, productCode, status).stream()
                .map(ApplicationResponse::fromDomain)
                .toList();
    }

    @PatchMapping("/{id}/approve")
    public ApplicationResponse approve(@PathVariable Long id) {
        return ApplicationResponse.fromDomain(approveUseCase.approve(id));
    }
}