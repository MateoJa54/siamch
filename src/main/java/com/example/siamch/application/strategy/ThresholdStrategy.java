package com.example.siamch.application.strategy;

import com.example.siamch.domain.model.Measurement;

public class ThresholdStrategy implements AnomalyDetectionStrategy {

    @Override
    public String name() { return "THRESHOLD"; }

    @Override
    public AnomalyResult detect(Measurement m, StationContext ctx) {
        boolean out = m.value() < ctx.min() || m.value() > ctx.max();
        if (!out) return new AnomalyResult(false, 0.0, "within_range", "LOW");

        // score simple proporcional a la distancia
        double dist = (m.value() < ctx.min()) ? (ctx.min() - m.value()) : (m.value() - ctx.max());
        double score = Math.min(1.0, dist / Math.max(1e-9, (ctx.max() - ctx.min())));
        String sev = score > 0.8 ? "CRITICAL" : score > 0.5 ? "HIGH" : "MEDIUM";
        return new AnomalyResult(true, score, "threshold_exceeded", sev);
    }
}
