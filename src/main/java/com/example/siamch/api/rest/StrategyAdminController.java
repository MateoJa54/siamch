package com.example.siamch.api.rest;

import com.example.siamch.infrastructure.persistence.entity.StationParameterStrategyEntity;
import com.example.siamch.infrastructure.persistence.repo.StationParameterStrategyJpaRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/strategies")
@Validated
public class StrategyAdminController {

    private final StationParameterStrategyJpaRepository repo;

    public StrategyAdminController(StationParameterStrategyJpaRepository repo) {
        this.repo = repo;
    }

    public record UpsertReq(
            @NotBlank String stationId,
            @NotBlank String parameter,
            @NotBlank String strategy,
            Map<String, Object> cfg
    ) {}

    @PostMapping
    public String upsert(@RequestBody @Validated UpsertReq req) {
        StationParameterStrategyEntity e = new StationParameterStrategyEntity();
        e.stationId = req.stationId();
        e.parameter = req.parameter();
        e.strategy = req.strategy();
        e.cfg = req.cfg();
        repo.save(e);
        return "ok";
    }
}
