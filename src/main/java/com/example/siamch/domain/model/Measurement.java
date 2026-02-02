package com.example.siamch.domain.model;

public record Measurement(
        String id,
        String stationId,
        String sensorId,
        String parameter,
        double value,
        long ts
) {}
