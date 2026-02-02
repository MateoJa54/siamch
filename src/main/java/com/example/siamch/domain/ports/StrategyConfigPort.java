package com.example.siamch.domain.ports;

import java.util.Optional;

public interface StrategyConfigPort {
    Optional<StrategyConfig> find(String stationId, String parameter);

    record StrategyConfig(String strategy, String cfgJson) {}
}
