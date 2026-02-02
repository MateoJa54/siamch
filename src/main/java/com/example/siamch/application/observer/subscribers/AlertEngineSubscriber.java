package com.example.siamch.application.observer.subscribers;

import com.example.siamch.application.observer.Observer;
import com.example.siamch.application.observer.TelemetryEventBus;
import com.example.siamch.application.strategy.AnomalyResult;
import com.example.siamch.domain.events.AlertCreatedEvent;
import com.example.siamch.domain.events.AnalysisCompletedEvent;
import com.example.siamch.domain.events.DomainEvent;
import com.example.siamch.domain.model.Alert;
import com.example.siamch.domain.model.AlertStatus;
import com.example.siamch.domain.model.Severity;
import com.example.siamch.domain.ports.AlertRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AlertEngineSubscriber implements Observer {

    private final AlertRepositoryPort alertRepo;
    private final TelemetryEventBus bus;

    public AlertEngineSubscriber(AlertRepositoryPort alertRepo, TelemetryEventBus bus) {
        this.alertRepo = alertRepo;
        this.bus = bus;
    }

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof AnalysisCompletedEvent;
    }

    @Override
    public void onEvent(DomainEvent event) {
        AnalysisCompletedEvent e = (AnalysisCompletedEvent) event;
        AnomalyResult r = e.result();

        if (!r.isAnomaly()) return;

        Severity severity = toSeverity(r.recommendedSeverity());

        Alert alert = new Alert(
                UUID.randomUUID().toString(),
                e.measurement().stationId(),
                e.measurement().parameter(),
                severity,
                "Anomaly detected: " + r.reason(),
                System.currentTimeMillis(),
                AlertStatus.OPEN
        );

        alertRepo.save(alert);
        bus.publish(new AlertCreatedEvent(alert));
    }

    private Severity toSeverity(String s) {
        if (s == null) return Severity.LOW;
        return switch (s.toUpperCase()) {
            case "CRITICAL" -> Severity.CRITICAL;
            case "HIGH" -> Severity.HIGH;
            case "MEDIUM" -> Severity.MEDIUM;
            default -> Severity.LOW;
        };
    }
}
