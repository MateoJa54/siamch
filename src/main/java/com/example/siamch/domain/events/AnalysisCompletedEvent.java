package com.example.siamch.domain.events;


import com.example.siamch.domain.model.Measurement;
import com.example.siamch.application.strategy.AnomalyResult;

public final class AnalysisCompletedEvent extends BaseDomainEvent {
    private final Measurement measurement;
    private final AnomalyResult result;

    public AnalysisCompletedEvent(Measurement measurement, AnomalyResult result) {
        this.measurement = measurement;
        this.result = result;
    }

    @Override public String type() { return "analytics.completed"; }

    public Measurement measurement() { return measurement; }
    public AnomalyResult result() { return result; }
}
