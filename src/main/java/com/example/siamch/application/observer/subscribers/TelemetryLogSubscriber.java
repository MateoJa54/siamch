package com.example.siamch.application.observer.subscribers;

import com.example.siamch.application.observer.Observer;
import com.example.siamch.domain.events.DomainEvent;
import com.example.siamch.domain.events.NewMeasurementEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TelemetryLogSubscriber implements Observer {

    private static final Logger log = LoggerFactory.getLogger(TelemetryLogSubscriber.class);

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof NewMeasurementEvent;
    }

    @Override
    public void onEvent(DomainEvent event) {
        NewMeasurementEvent e = (NewMeasurementEvent) event;
        log.info("[EVENT] {} station={} param={} value={} at={}",
                e.type(), e.stationId(), e.parameter(), e.value(), e.occurredAt());
    }
}
