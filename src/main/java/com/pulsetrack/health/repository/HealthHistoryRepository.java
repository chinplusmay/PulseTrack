package com.pulsetrack.health.repository;

import com.pulsetrack.health.entity.HealthHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pulsetrack.common.entity.User;
import com.pulsetrack.common.enums.HealthStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface HealthHistoryRepository extends JpaRepository<HealthHistory, Long> {
    Page<HealthHistory> findByMonitorIdOrderByTimestampDesc(Long monitorId, Pageable pageable);
    
    long countByMonitorOwner(User owner);
    
    long countByMonitorOwnerAndStatus(User owner, HealthStatus status);
    
    @Query("SELECT AVG(h.responseTime) FROM HealthHistory h WHERE h.monitor.owner = :owner")
    Double getAverageResponseTimeByMonitorOwner(@Param("owner") User owner);
}
