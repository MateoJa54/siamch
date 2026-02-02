package com.example.siamch.domain.model;

public record Alert(
        String id,
        String stationId,
        String parameter,
        Severity severity,
        String message,
        long ts,
        AlertStatus status
) {
}


