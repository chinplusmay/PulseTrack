package com.pulsetrack.scheduler;

import com.pulsetrack.health.service.HealthCheckService;
import com.pulsetrack.monitor.entity.Monitor;
import com.pulsetrack.monitor.repository.MonitorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiMonitorScheduler {

    private final MonitorRepository monitorRepository;
    private final HealthCheckService healthCheckService;

    @Scheduled(cron = "0 * * * * *")
    public void runHealthChecks() {
        log.info("Starting scheduled API health checks...");
        List<Monitor> enabledMonitors = monitorRepository.findByEnabledTrue();
        
        if (enabledMonitors.isEmpty()) {
            log.info("No enabled monitors found to check.");
            return;
        }

        enabledMonitors.forEach(healthCheckService::check);
        
        log.info("Triggered health checks for {} monitors.", enabledMonitors.size());
    }
}
