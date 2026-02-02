package com.example.siamch.domain.events;

public final class NewMeasurementEvent extends BaseDomainEvent {
    private final String stationId;
    private final String parameter;
    private final double value;

    public NewMeasurementEvent(String stationId, String parameter, double value) {
        this.stationId = stationId;
        this.parameter = parameter;
        this.value = value;
    }

    @Override public String type() { return "telemetry.new_measurement"; }

    public String stationId() { return stationId; }
    public String parameter() { return parameter; }
    public double value() { return value; }
}
