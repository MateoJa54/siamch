package com.example.siamch.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "measurements")
public class MeasurementEntity {
  @Id public String id;

  @Column(name = "station_id")
  public String stationId;

  @Column(name = "sensor_id")
  public String sensorId;

  public String parameter;
  public double value;

  @Column(name = "ts")
  public long ts;
}
