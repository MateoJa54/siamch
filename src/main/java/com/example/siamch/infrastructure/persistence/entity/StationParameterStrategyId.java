package com.example.siamch.infrastructure.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

public class StationParameterStrategyId implements Serializable {
    public String stationId;
    public String parameter;

    public StationParameterStrategyId() {}

    public StationParameterStrategyId(String stationId, String parameter) {
        this.stationId = stationId;
        this.parameter = parameter;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StationParameterStrategyId that)) return false;
        return Objects.equals(stationId, that.stationId) &&
               Objects.equals(parameter, that.parameter);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stationId, parameter);
    }
}
