package com.pulsetrack.incident.repository;

import com.pulsetrack.common.entity.User;
import com.pulsetrack.common.enums.IncidentStatus;
import com.pulsetrack.incident.entity.Incident;
import com.pulsetrack.monitor.entity.Monitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Optional<Incident> findByMonitorAndStatus(Monitor monitor, IncidentStatus status);
    List<Incident> findByMonitorOwnerOrderByStartTimeDesc(User owner);
    long countByMonitorOwnerAndStatus(User owner, IncidentStatus status);
    long countByMonitorOwnerAndStartTimeBetween(User owner, java.time.LocalDateTime start, java.time.LocalDateTime end);
}
