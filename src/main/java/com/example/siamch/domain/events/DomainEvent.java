package com.example.siamch.domain.events;

public interface DomainEvent {
    String type();
    long occurredAt();
    String id();
}

