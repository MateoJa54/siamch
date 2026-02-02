package com.example.siamch.infrastructure.persistence.repo;

import com.example.siamch.infrastructure.persistence.entity.MeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeasurementJpaRepository extends JpaRepository<MeasurementEntity, String> {
    List<MeasurementEntity> findTop200ByStationIdAndParameterOrderByTsDesc(String stationId, String parameter);
}
