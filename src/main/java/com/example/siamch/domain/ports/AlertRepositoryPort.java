package com.example.siamch.domain.ports;

import com.example.siamch.domain.model.Alert;

public interface AlertRepositoryPort {
    void save(Alert a);
}
