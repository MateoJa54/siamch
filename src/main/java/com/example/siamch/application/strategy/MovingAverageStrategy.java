package com.example.siamch.application.strategy;

import com.example.siamch.domain.model.Measurement;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MovingAverageStrategy implements AnomalyDetectionStrategy {

    private final Map<String, Deque<Double>> windows = new ConcurrentHashMap<>();

    @Override
    public String name() { return "MOVING_AVERAGE"; }

    @Override
    public AnomalyResult detect(Measurement m, StationContext ctx) {
        String key = ctx.stationId() + "|" + ctx.parameter();
        Deque<Double> w = windows.computeIfAbsent(key, k -> new ArrayDeque<>());

        w.addLast(m.value());
        while (w.size() > Math.max(1, ctx.windowSize())) w.removeFirst();

        double avg = w.stream().mapToDouble(Double::doubleValue).average().orElse(m.value());
        double diff = Math.abs(m.value() - avg);

        // umbral simple: si se aleja demasiado del promedio (ej. 10% del rango)
        double range = Math.max(1e-9, (ctx.max() - ctx.min()));
        boolean anomaly = diff > 0.10 * range;

        double score = Math.min(1.0, diff / range);
        String sev = score > 0.8 ? "CRITICAL" : score > 0.5 ? "HIGH" : anomaly ? "MEDIUM" : "LOW";

        return new AnomalyResult(anomaly, score, "moving_average_deviation", sev);
    }
}
