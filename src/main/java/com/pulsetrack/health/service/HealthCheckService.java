package com.pulsetrack.health.service;

import com.pulsetrack.common.enums.HealthStatus;
import com.pulsetrack.health.entity.HealthHistory;
import com.pulsetrack.health.repository.HealthHistoryRepository;
import com.pulsetrack.incident.service.IncidentService;
import com.pulsetrack.monitor.entity.Monitor;
import com.pulsetrack.monitor.repository.MonitorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckService {

    private final WebClient webClient;
    private final HealthHistoryRepository healthHistoryRepository;
    private final IncidentService incidentService;
    private final MonitorRepository monitorRepository;

    public void check(Monitor monitor) {
        log.info("Starting scheduled check for monitor: {} (URL: {})", monitor.getName(), monitor.getUrl());
        long startTime = System.currentTimeMillis();

        webClient.method(HttpMethod.valueOf(monitor.getHttpMethod().name()))
                .uri(monitor.getUrl())
                .headers(headers -> {
                    if (monitor.getHeaders() != null) {
                        monitor.getHeaders().forEach(headers::add);
                    }
                })
                .retrieve()
                .toEntity(String.class)
                .timeout(Duration.ofMillis(monitor.getTimeout()))
                .publishOn(Schedulers.boundedElastic())
                .subscribe(
                        response -> handleSuccess(monitor, response, startTime),
                        error -> handleError(monitor, error, startTime)
                );
    }

    private void handleSuccess(Monitor monitor, ResponseEntity<String> response, long startTime) {
        long responseTime = System.currentTimeMillis() - startTime;
        HealthStatus status = HealthStatus.UP;
        String errorMessage = null;

        // Check expected status code
        if (monitor.getExpectedStatus() != null && response.getStatusCode().value() != monitor.getExpectedStatus()) {
            status = HealthStatus.DOWN;
            errorMessage = "Expected status " + monitor.getExpectedStatus() + " but got " + response.getStatusCode().value();
        }

        // Check expected keyword
        if (status == HealthStatus.UP && monitor.getExpectedKeyword() != null && !monitor.getExpectedKeyword().isEmpty()) {
            String body = response.getBody();
            if (body == null || !body.contains(monitor.getExpectedKeyword())) {
                status = HealthStatus.DOWN;
                errorMessage = "Expected keyword '" + monitor.getExpectedKeyword() + "' not found in response";
            }
        }

        processIncidentLogic(monitor, status, errorMessage);
        saveHistory(monitor, status, response.getStatusCode().value(), responseTime, errorMessage);
    }

    private void handleError(Monitor monitor, Throwable error, long startTime) {
        long responseTime = System.currentTimeMillis() - startTime;
        HealthStatus status = HealthStatus.DOWN;
        String errorMessage = error.getMessage();
        
        processIncidentLogic(monitor, status, errorMessage);
        saveHistory(monitor, status, null, responseTime, errorMessage);
    }

    private void processIncidentLogic(Monitor monitor, HealthStatus status, String errorMessage) {
        if (status == HealthStatus.UP) {
            if (monitor.getConsecutiveFailures() > 0) {
                monitor.setConsecutiveFailures(0);
                monitorRepository.save(monitor);
            }
            incidentService.handleRecovery(monitor);
        } else {
            monitor.setConsecutiveFailures(monitor.getConsecutiveFailures() + 1);
            monitorRepository.save(monitor);
            incidentService.handleFailure(monitor, errorMessage);
        }
    }

    private void saveHistory(Monitor monitor, HealthStatus status, Integer statusCode, long responseTime, String errorMessage) {
        HealthHistory history = HealthHistory.builder()
                .monitor(monitor)
                .status(status)
                .statusCode(statusCode)
                .responseTime(responseTime)
                .errorMessage(errorMessage)
                .timestamp(LocalDateTime.now())
                .build();
        
        healthHistoryRepository.save(history);
        log.info("Saved health check for monitor {} (URL: {}), Status: {} in {}ms", 
                monitor.getName(), monitor.getUrl(), status, responseTime);
    }
}
