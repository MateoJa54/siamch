package com.example.siamch.infrastructure.persistence.repo;

import com.example.siamch.infrastructure.persistence.entity.CommandAuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandAuditJpaRepository extends JpaRepository<CommandAuditEntity, Long> {
    List<CommandAuditEntity> findTop100ByOrderByTsDesc();
}
