package com.example.siamch.application.observer;
import com.example.siamch.domain.events.DomainEvent;

public interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void publish(DomainEvent e);
}