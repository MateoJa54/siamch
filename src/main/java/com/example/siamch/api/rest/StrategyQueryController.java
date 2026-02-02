package com.example.siamch.api.rest;

import com.example.siamch.infrastructure.persistence.entity.StationParameterStrategyEntity;
import com.example.siamch.infrastructure.persistence.entity.StationParameterStrategyId;
import com.example.siamch.infrastructure.persistence.repo.StationParameterStrategyJpaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/admin/strategies")
public class StrategyQueryController {

    private final StationParameterStrategyJpaRepository repo;

    public StrategyQueryController(StationParameterStrategyJpaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Optional<StationParameterStrategyEntity> get(
            @RequestParam String stationId,
            @RequestParam String parameter
    ) {
        return repo.findById(new StationParameterStrategyId(stationId, parameter));
    }
}
