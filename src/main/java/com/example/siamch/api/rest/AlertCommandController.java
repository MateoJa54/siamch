package com.example.siamch.api.rest;

import com.example.siamch.application.command.CommandBus;
import com.example.siamch.application.command.CommandResult;
import com.example.siamch.application.command.concrete.AcknowledgeAlertCommand;
import com.example.siamch.application.observer.TelemetryEventBus;
import com.example.siamch.domain.ports.AlertStatusPort;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alerts")
@Validated
public class AlertCommandController {

    private final CommandBus commandBus;
    private final AlertStatusPort alertStatusPort;
    private final TelemetryEventBus bus;

    public AlertCommandController(CommandBus commandBus, AlertStatusPort alertStatusPort, TelemetryEventBus bus) {
        this.commandBus = commandBus;
        this.alertStatusPort = alertStatusPort;
        this.bus = bus;
    }

    public record AckReq(@NotBlank String actorId) {}

    @PostMapping("/{id}/ack")
    public CommandResult ack(@PathVariable("id") String alertId, @RequestBody @Validated AckReq req) {
        return commandBus.dispatch(new AcknowledgeAlertCommand(req.actorId(), alertId, alertStatusPort, bus));
    }
}
