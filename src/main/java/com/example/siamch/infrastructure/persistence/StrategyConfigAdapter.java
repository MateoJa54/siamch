package com.example.siamch.infrastructure.persistence;

import com.example.siamch.domain.ports.StrategyConfigPort;
import com.example.siamch.infrastructure.persistence.entity.StationParameterStrategyId;
import com.example.siamch.infrastructure.persistence.repo.StationParameterStrategyJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StrategyConfigAdapter implements StrategyConfigPort {

    private final StationParameterStrategyJpaRepository repo;

    public StrategyConfigAdapter(StationParameterStrategyJpaRepository repo) {
        this.repo = repo;
    }

@Override
public Optional<StrategyConfig> find(String stationId, String parameter) {
    return repo.findById(new StationParameterStrategyId(stationId, parameter))
            .map(e -> new StrategyConfig(e.strategy, e.cfg == null ? null : e.cfg.toString()));
}

}
