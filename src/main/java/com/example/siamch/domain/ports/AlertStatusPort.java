package com.example.siamch.domain.ports;

public interface AlertStatusPort {
    void acknowledge(String alertId, String actorId);
}
