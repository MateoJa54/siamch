package com.example.siamch.domain.events;

import java.time.Instant;
import java.util.UUID;

public abstract class BaseDomainEvent implements DomainEvent {
    private final String id = UUID.randomUUID().toString();
    private final long occurredAt = Instant.now().toEpochMilli();

    @Override public String id() { return id; }
    @Override public long occurredAt() { return occurredAt; }
}
