package com.example.siamch.api.rest;

import com.example.siamch.application.usecases.IngestMeasurementUseCase;
import com.example.siamch.domain.model.Measurement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/measurements")
@Validated
public class MeasurementController {

    private final IngestMeasurementUseCase useCase;

    public MeasurementController(IngestMeasurementUseCase useCase) {
        this.useCase = useCase;
    }

    public record CreateMeasurementReq(
            @NotBlank String stationId,
            @NotBlank String sensorId,
            @NotBlank String parameter,
            @NotNull Double value,
            @NotNull Long ts
    ) {}

    @PostMapping
    public Measurement create(@RequestBody @Validated CreateMeasurementReq req) {
        return useCase.ingest(req.stationId(), req.sensorId(), req.parameter(), req.value(), req.ts());
    }
}
