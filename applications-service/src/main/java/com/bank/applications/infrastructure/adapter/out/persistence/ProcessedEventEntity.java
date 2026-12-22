package com.bank.applications.infrastructure.adapter.out.persistence;

import com.bank.applications.domain.model.ApplicationStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "processed_events")
public class ProcessedEventEntity {

    @Id
    private UUID eventId;
    private String eventType;
    private OffsetDateTime processedAt;

    protected ProcessedEventEntity() {}

    public ProcessedEventEntity(UUID eventId, String eventType, OffsetDateTime processedAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.processedAt = processedAt;
    }
}