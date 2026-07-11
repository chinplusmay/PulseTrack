package com.pulsetrack.dashboard.service;

import com.pulsetrack.auth.UserRepository;
import com.pulsetrack.common.entity.User;
import com.pulsetrack.common.enums.HealthStatus;
import com.pulsetrack.common.enums.IncidentStatus;
import com.pulsetrack.dashboard.dto.DashboardResponse;
import com.pulsetrack.exception.ResourceNotFoundException;
import com.pulsetrack.health.repository.HealthHistoryRepository;
import com.pulsetrack.incident.repository.IncidentRepository;
import com.pulsetrack.monitor.repository.MonitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final MonitorRepository monitorRepository;
    private final HealthHistoryRepository healthHistoryRepository;
    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboardData(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));

        long totalApis = monitorRepository.countByOwner(user);
        long downApis = monitorRepository.countByOwnerAndConsecutiveFailuresGreaterThanEqual(user, 3);
        long healthyApis = totalApis - downApis;

        Double averageResponseTime = healthHistoryRepository.getAverageResponseTimeByMonitorOwner(user);
        if (averageResponseTime == null) {
            averageResponseTime = 0.0;
        }

        long totalHealthChecks = healthHistoryRepository.countByMonitorOwner(user);
        long successfulChecks = healthHistoryRepository.countByMonitorOwnerAndStatus(user, HealthStatus.UP);
        
        Double overallUptimePercentage = 0.0;
        if (totalHealthChecks > 0) {
            overallUptimePercentage = ((double) successfulChecks / totalHealthChecks) * 100.0;
        }

        long openIncidents = incidentRepository.countByMonitorOwnerAndStatus(user, IncidentStatus.OPEN);

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        long todaysIncidents = incidentRepository.countByMonitorOwnerAndStartTimeBetween(user, startOfDay, endOfDay);

        return DashboardResponse.builder()
                .totalApis(totalApis)
                .healthyApis(healthyApis)
                .downApis(downApis)
                .averageResponseTime(Math.round(averageResponseTime * 100.0) / 100.0)
                .totalHealthChecks(totalHealthChecks)
                .todaysIncidents(todaysIncidents)
                .overallUptimePercentage(Math.round(overallUptimePercentage * 100.0) / 100.0)
                .openIncidents(openIncidents)
                .build();
    }
}
