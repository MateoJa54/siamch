package com.example.siamch.infrastructure.persistence.entity;
import jakarta.persistence.Column;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "alerts")
public class AlertEntity {
  @Id public String id;

  @Column(name = "station_id")
  public String stationId;

  public String parameter;
  public String severity;
  public String message;

  @Column(name = "ts")
  public long ts;

  public String status;
}
