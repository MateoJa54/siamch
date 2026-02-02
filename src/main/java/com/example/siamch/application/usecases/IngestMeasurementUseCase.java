package com.example.siamch.application.usecases;

import com.example.siamch.application.observer.TelemetryEventBus;
import com.example.siamch.domain.events.NewMeasurementEvent;
import com.example.siamch.domain.model.Measurement;
import com.example.siamch.domain.ports.MeasurementRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class IngestMeasurementUseCase {

    private final MeasurementRepositoryPort measurementRepo;
    private final TelemetryEventBus bus;

    public IngestMeasurementUseCase(MeasurementRepositoryPort measurementRepo, TelemetryEventBus bus) {
        this.measurementRepo = measurementRepo;
        this.bus = bus;
    }

    public Measurement ingest(String stationId, String sensorId, String parameter, double value, long ts) {
        Measurement m = new Measurement(
                UUID.randomUUID().toString(),
                stationId,
                sensorId,
                parameter,
                value,
                ts
        );

        measurementRepo.save(m);
        bus.publish(new NewMeasurementEvent(stationId, parameter, value)); 
        return m;
    }
}
