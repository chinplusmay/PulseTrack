package com.pulsetrack.incident.service;

import com.pulsetrack.auth.UserRepository;
import com.pulsetrack.common.entity.User;
import com.pulsetrack.common.enums.IncidentStatus;
import com.pulsetrack.exception.ResourceNotFoundException;
import com.pulsetrack.incident.dto.IncidentDto;
import com.pulsetrack.incident.entity.Incident;
import com.pulsetrack.incident.repository.IncidentRepository;
import com.pulsetrack.monitor.entity.Monitor;
import com.pulsetrack.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public void handleFailure(Monitor monitor, String reason) {
        if (monitor.getConsecutiveFailures() >= 3) {
            incidentRepository.findByMonitorAndStatus(monitor, IncidentStatus.OPEN)
                    .ifPresentOrElse(
                            incident -> log.debug("Incident already open for monitor: {}", monitor.getName()),
                            () -> {
                                Incident incident = Incident.builder()
                                        .monitor(monitor)
                                        .status(IncidentStatus.OPEN)
                                        .reason(reason)
                                        .build();
                                incidentRepository.save(incident);
                                log.warn("Opened new incident for monitor: {} due to: {}", monitor.getName(), reason);
                                notificationService.sendIncidentOpenEmail(monitor, incident);
                            }
                    );
        }
    }

    @Override
    @Transactional
    public void handleRecovery(Monitor monitor) {
        incidentRepository.findByMonitorAndStatus(monitor, IncidentStatus.OPEN)
                .ifPresent(incident -> {
                    LocalDateTime now = LocalDateTime.now();
                    long downtime = Duration.between(incident.getStartTime(), now).getSeconds();
                    
                    incident.setStatus(IncidentStatus.RESOLVED);
                    incident.setEndTime(now);
                    incident.setDowntimeDuration(downtime);
                    
                    incidentRepository.save(incident);
                    log.info("Resolved incident for monitor: {}. Downtime was {} seconds.", monitor.getName(), downtime);
                    notificationService.sendIncidentResolvedEmail(monitor, incident);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentDto> getAllIncidents(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));

        return incidentRepository.findByMonitorOwnerOrderByStartTimeDesc(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private IncidentDto mapToDto(Incident incident) {
        return IncidentDto.builder()
                .id(incident.getId())
                .monitorId(incident.getMonitor().getId())
                .monitorName(incident.getMonitor().getName())
                .status(incident.getStatus().name())
                .reason(incident.getReason())
                .startTime(incident.getStartTime())
                .endTime(incident.getEndTime())
                .downtimeDuration(incident.getDowntimeDuration())
                .build();
    }
}
