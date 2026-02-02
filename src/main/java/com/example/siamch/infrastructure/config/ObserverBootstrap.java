package com.example.siamch.infrastructure.config;

import com.example.siamch.application.observer.Observer;
import com.example.siamch.application.observer.TelemetryEventBus;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Component
public class ObserverBootstrap {

    private final TelemetryEventBus bus;
    private final List<Observer> observers;

    public ObserverBootstrap(TelemetryEventBus bus, List<Observer> observers) {
        this.bus = bus;
        this.observers = observers;
    }

    @PostConstruct
    public void init() {
        observers.forEach(bus::attach);
    }
}
