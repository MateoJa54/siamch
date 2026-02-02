package com.example.siamch.application.strategy;

public record AnomalyResult(
        boolean isAnomaly,
        double score,
        String reason,
        String recommendedSeverity // lo mapeas luego a enum si quieres
) {}
