package com.example.siamch.application.observer.subscribers;

import com.example.siamch.application.observer.Observer;
import com.example.siamch.application.observer.TelemetryEventBus;
import com.example.siamch.application.strategy.*;
import com.example.siamch.domain.events.AnalysisCompletedEvent;
import com.example.siamch.domain.events.DomainEvent;
import com.example.siamch.domain.events.NewMeasurementEvent;
import com.example.siamch.domain.model.Measurement;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AnalyticsSubscriber implements Observer {

    private final StrategyResolver resolver;
    private final TelemetryEventBus bus;

    public AnalyticsSubscriber(StrategyResolver resolver, TelemetryEventBus bus) {
        this.resolver = resolver;
        this.bus = bus;
    }

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof NewMeasurementEvent;
    }

    @Override
    public void onEvent(DomainEvent event) {
        NewMeasurementEvent e = (NewMeasurementEvent) event;

        AnomalyDetectionStrategy strategy = resolver.resolve(e.stationId(), e.parameter());
        StationContext ctx = resolver.contextFor(e.stationId(), e.parameter());

        // measurement “temporal” para analítica (luego vendrá de DB o del evento real)
        Measurement m = new Measurement(
                UUID.randomUUID().toString(),
                e.stationId(),
                "N/A",
                e.parameter(),
                e.value(),
                e.occurredAt()
        );

        AnomalyResult result = strategy.detect(m, ctx);
        bus.publish(new AnalysisCompletedEvent(m, result));
    }
}
