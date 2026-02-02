package com.example.siamch.application.strategy;

public record StationContext(
        String stationId,
        String parameter,
        double min,
        double max,
        int windowSize
) {}
