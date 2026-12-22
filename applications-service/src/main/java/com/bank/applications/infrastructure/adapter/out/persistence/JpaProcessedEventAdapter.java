package com.bank.applications.infrastructure.adapter.out.persistence;

import com.bank.applications.application.port.out.ProcessedEventPort;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaProcessedEventAdapter implements ProcessedEventPort {

    private final SpringDataProcessedEventRepository repository;

    public JpaProcessedEventAdapter(SpringDataProcessedEventRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean alreadyProcessed(UUID eventId) {
        return repository.existsById(eventId);
    }

    @Override
    @Transactional
    public void markProcessed(UUID eventId, String eventType) {
        repository.save(new ProcessedEventEntity(eventId, eventType, OffsetDateTime.now()));
    }
}