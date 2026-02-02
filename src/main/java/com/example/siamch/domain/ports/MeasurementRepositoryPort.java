package com.example.siamch.domain.ports;

import com.example.siamch.domain.model.Measurement;

public interface MeasurementRepositoryPort {
    void save(Measurement m);
}
