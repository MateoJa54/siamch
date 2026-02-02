package com.example.siamch.infrastructure.persistence;

import com.example.siamch.domain.model.Alert;
import com.example.siamch.domain.ports.AlertRepositoryPort;
import com.example.siamch.infrastructure.persistence.entity.AlertEntity;
import com.example.siamch.infrastructure.persistence.repo.AlertJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class AlertRepositoryAdapter implements AlertRepositoryPort {

    private final AlertJpaRepository repo;

    public AlertRepositoryAdapter(AlertJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public void save(Alert a) {
        AlertEntity e = new AlertEntity();
        e.id = a.id();
        e.stationId = a.stationId();
        e.parameter = a.parameter();
        e.severity = a.severity().name();
        e.message = a.message();
        e.ts = a.ts();
        e.status = a.status().name();
        repo.save(e);
    }
}
