package com.example.siamch.application.observer;


import com.example.siamch.domain.events.DomainEvent;

public interface Observer {
    boolean supports(DomainEvent event);
    void onEvent(DomainEvent event);
}
