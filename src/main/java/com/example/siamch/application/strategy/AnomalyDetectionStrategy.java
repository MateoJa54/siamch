package com.example.siamch.application.strategy;

import com.example.siamch.domain.model.Measurement;

public interface AnomalyDetectionStrategy {
    String name();
    AnomalyResult detect(Measurement m, StationContext ctx);
}
