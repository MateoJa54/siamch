package com.example.siamch.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "station_parameter_strategy")
@IdClass(StationParameterStrategyId.class)
public class StationParameterStrategyEntity {

    @Id
    @Column(name = "station_id")
    public String stationId;

    @Id
    public String parameter;

    public String strategy;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    public Map<String, Object> cfg;
}
