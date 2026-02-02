package com.example.siamch.domain.events;

import com.example.siamch.domain.model.Alert;

public final class AlertCreatedEvent extends BaseDomainEvent {
    private final Alert alert;

    public AlertCreatedEvent(Alert alert) {
        this.alert = alert;
    }

    @Override public String type() { return "alerts.created"; }

    public Alert alert() { return alert; }
}
