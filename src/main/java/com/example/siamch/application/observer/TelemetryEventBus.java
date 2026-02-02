package com.example.siamch.application.observer;

import com.example.siamch.domain.events.DomainEvent;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class TelemetryEventBus implements Subject {

    private static final TelemetryEventBus INSTANCE = new TelemetryEventBus();
    private final List<Observer> observers = new CopyOnWriteArrayList<>();

    private TelemetryEventBus() {}

    public static TelemetryEventBus getInstance() {
        return INSTANCE;
    }

    @Override
    public void attach(Observer o) {
        observers.add(o);
    }

    @Override
    public void detach(Observer o) {
        observers.remove(o);
    }

    @Override
    public void publish(DomainEvent e) {
        for (Observer o : observers) {
            if (o.supports(e)) {
                o.onEvent(e);
            }
        }
    }
}
