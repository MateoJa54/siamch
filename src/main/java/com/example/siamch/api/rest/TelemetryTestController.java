package com.example.siamch.api.rest;

import com.example.siamch.application.observer.TelemetryEventBus;
import com.example.siamch.domain.events.NewMeasurementEvent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@Validated
public class TelemetryTestController {

    private final TelemetryEventBus bus;

    public TelemetryTestController(TelemetryEventBus bus) {
        this.bus = bus;
    }

    public record PublishMeasurementReq(
            @NotBlank String stationId,
            @NotBlank String parameter,
            @NotNull Double value
    ) {}

    @PostMapping("/publish")
    public String publish(@RequestBody @Validated PublishMeasurementReq req) {
        bus.publish(new NewMeasurementEvent(req.stationId(), req.parameter(), req.value()));
        return "ok";
    }
}
