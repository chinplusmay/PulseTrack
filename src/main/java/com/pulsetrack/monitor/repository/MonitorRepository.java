package com.pulsetrack.monitor.repository;

import com.pulsetrack.common.entity.User;
import com.pulsetrack.monitor.entity.Monitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MonitorRepository extends JpaRepository<Monitor, Long> {
    List<Monitor> findByOwner(User owner);
    Optional<Monitor> findByIdAndOwner(Long id, User owner);
    List<Monitor> findByEnabledTrue();
    long countByOwner(User owner);
    long countByOwnerAndConsecutiveFailuresGreaterThanEqual(User owner, Integer consecutiveFailures);
}
