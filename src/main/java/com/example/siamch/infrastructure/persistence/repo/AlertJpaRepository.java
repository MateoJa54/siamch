package com.example.siamch.infrastructure.persistence.repo;

import com.example.siamch.infrastructure.persistence.entity.AlertEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AlertJpaRepository extends JpaRepository<AlertEntity, String> {

    // Queries para dashboard
    List<AlertEntity> findTop50ByOrderByTsDesc();
    List<AlertEntity> findTop50ByStatusOrderByTsDesc(String status);
    List<AlertEntity> findTop50ByStationIdOrderByTsDesc(String stationId);
    List<AlertEntity> findTop50ByStationIdAndStatusOrderByTsDesc(String stationId, String status);

    // Command: ACK
    @Modifying
    @Transactional
    @Query("update AlertEntity a set a.status = 'ACKED' where a.id = :id")
    int ackById(String id);
}
