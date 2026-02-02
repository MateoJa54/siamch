package com.example.siamch.infrastructure.persistence;

import com.example.siamch.domain.model.Measurement;
import com.example.siamch.domain.ports.MeasurementRepositoryPort;
import com.example.siamch.infrastructure.persistence.entity.MeasurementEntity;
import com.example.siamch.infrastructure.persistence.repo.MeasurementJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class MeasurementRepositoryAdapter implements MeasurementRepositoryPort {

    private final MeasurementJpaRepository repo;

    public MeasurementRepositoryAdapter(MeasurementJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public void save(Measurement m) {
        MeasurementEntity e = new MeasurementEntity();
        e.id = m.id();
        e.stationId = m.stationId();
        e.sensorId = m.sensorId();
        e.parameter = m.parameter();
        e.value = m.value();
        e.ts = m.ts();
        repo.save(e);
    }
}
