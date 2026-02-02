package com.example.siamch.infrastructure.realtime.dto;

import com.example.siamch.domain.model.Alert;

public record AlertPushDto(
        String id,
        String stationId,
        String parameter,
        String severity,
        String message,
        long ts,
        String status
) {
    public static AlertPushDto from(Alert a) {
        return new AlertPushDto(
                a.id(),
                a.stationId(),
                a.parameter(),
                a.severity().name(),
                a.message(),
                a.ts(),
                a.status().name()
        );
    }
}
