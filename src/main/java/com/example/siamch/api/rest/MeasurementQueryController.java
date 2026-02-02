package com.example.siamch.api.rest;

import com.example.siamch.infrastructure.persistence.entity.MeasurementEntity;
import com.example.siamch.infrastructure.persistence.repo.MeasurementJpaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stations")
public class MeasurementQueryController {

    private final MeasurementJpaRepository repo;

    public MeasurementQueryController(MeasurementJpaRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{stationId}/measurements")
    public List<MeasurementEntity> last(
            @PathVariable String stationId,
            @RequestParam String parameter
    ) {
        return repo.findTop200ByStationIdAndParameterOrderByTsDesc(stationId, parameter);
    }
}
