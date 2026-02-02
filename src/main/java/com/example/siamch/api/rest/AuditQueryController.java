package com.example.siamch.api.rest;

import com.example.siamch.infrastructure.persistence.entity.CommandAuditEntity;
import com.example.siamch.infrastructure.persistence.repo.CommandAuditJpaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit")
public class AuditQueryController {

    private final CommandAuditJpaRepository repo;

    public AuditQueryController(CommandAuditJpaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<CommandAuditEntity> last() {
        return repo.findTop100ByOrderByTsDesc();
    }
}
