package com.example.siamch.api.rest;

import com.example.siamch.infrastructure.persistence.entity.AlertEntity;
import com.example.siamch.infrastructure.persistence.repo.AlertJpaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alerts")
public class AlertQueryController {

    private final AlertJpaRepository repo;

    public AlertQueryController(AlertJpaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<AlertEntity> list(
            @RequestParam(required = false) String stationId,
            @RequestParam(required = false) String status
    ) {
        if (stationId != null && status != null) {
            return repo.findTop50ByStationIdAndStatusOrderByTsDesc(stationId, status);
        }
        if (stationId != null) {
            return repo.findTop50ByStationIdOrderByTsDesc(stationId);
        }
        if (status != null) {
            return repo.findTop50ByStatusOrderByTsDesc(status);
        }
        return repo.findTop50ByOrderByTsDesc();
    }
}
