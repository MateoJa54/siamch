package com.example.siamch.infrastructure.persistence.repo;

import com.example.siamch.infrastructure.persistence.entity.StationParameterStrategyEntity;
import com.example.siamch.infrastructure.persistence.entity.StationParameterStrategyId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationParameterStrategyJpaRepository
        extends JpaRepository<StationParameterStrategyEntity, StationParameterStrategyId> {}
