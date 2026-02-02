package com.example.siamch.application.command.concrete;

import com.example.siamch.application.command.Command;
import com.example.siamch.application.command.CommandResult;
import com.example.siamch.application.observer.TelemetryEventBus;
import com.example.siamch.domain.events.AlertAcknowledgedEvent;
import com.example.siamch.domain.ports.AlertStatusPort;

public class AcknowledgeAlertCommand implements Command<CommandResult> {

    private final String actorId;
    private final String alertId;
    private final AlertStatusPort alertStatusPort;
    private final TelemetryEventBus bus;

    public AcknowledgeAlertCommand(
            String actorId,
            String alertId,
            AlertStatusPort alertStatusPort,
            TelemetryEventBus bus
    ) {
        this.actorId = actorId;
        this.alertId = alertId;
        this.alertStatusPort = alertStatusPort;
        this.bus = bus;
    }

    @Override public String name() { return "AcknowledgeAlertCommand"; }
    @Override public String actorId() { return actorId; }

    @Override
    public String payload() {
        return "{\"alertId\":\"" + alertId + "\"}";
    }

    @Override
    public CommandResult execute() {
        alertStatusPort.acknowledge(alertId, actorId);
        bus.publish(new AlertAcknowledgedEvent(alertId, actorId));
        return new CommandResult(true, "Alert ACKED");
    }
}
