package com.example.siamch.domain.events;

public final class AlertAcknowledgedEvent extends BaseDomainEvent {
    private final String alertId;
    private final String actorId;

    public AlertAcknowledgedEvent(String alertId, String actorId) {
        this.alertId = alertId;
        this.actorId = actorId;
    }

    @Override public String type() { return "alerts.acknowledged"; }

    public String alertId() { return alertId; }
    public String actorId() { return actorId; }
}
