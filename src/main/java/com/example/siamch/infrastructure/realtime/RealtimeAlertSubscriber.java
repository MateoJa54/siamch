package com.example.siamch.infrastructure.realtime;

import com.example.siamch.application.observer.Observer;
import com.example.siamch.domain.events.AlertCreatedEvent;
import com.example.siamch.domain.events.DomainEvent;
import com.example.siamch.infrastructure.realtime.dto.AlertPushDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class RealtimeAlertSubscriber implements Observer {

    private final SimpMessagingTemplate messaging;

    public RealtimeAlertSubscriber(SimpMessagingTemplate messaging) {
        this.messaging = messaging;
    }

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof AlertCreatedEvent;
    }

    @Override
    public void onEvent(DomainEvent event) {
        AlertCreatedEvent e = (AlertCreatedEvent) event;
        messaging.convertAndSend("/topic/alerts", AlertPushDto.from(e.alert()));
    }
    
}
