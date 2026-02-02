package com.example.siamch.infrastructure.realtime;

import com.example.siamch.application.observer.Observer;
import com.example.siamch.domain.events.AlertAcknowledgedEvent;
import com.example.siamch.domain.events.DomainEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class RealtimeAckSubscriber implements Observer {

    private final SimpMessagingTemplate messaging;

    public RealtimeAckSubscriber(SimpMessagingTemplate messaging) {
        this.messaging = messaging;
    }

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof AlertAcknowledgedEvent;
    }

    @Override
    public void onEvent(DomainEvent event) {
        AlertAcknowledgedEvent e = (AlertAcknowledgedEvent) event;
        messaging.convertAndSend("/topic/alerts/ack", e.alertId());
    }
}
