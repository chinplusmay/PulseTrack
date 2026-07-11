package com.pulsetrack.health.service;

import com.pulsetrack.auth.UserRepository;
import com.pulsetrack.common.entity.User;
import com.pulsetrack.exception.ResourceNotFoundException;
import com.pulsetrack.health.dto.HealthHistoryDto;
import com.pulsetrack.health.entity.HealthHistory;
import com.pulsetrack.health.repository.HealthHistoryRepository;
import com.pulsetrack.monitor.entity.Monitor;
import com.pulsetrack.monitor.repository.MonitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HealthHistoryServiceImpl implements HealthHistoryService {

    private final HealthHistoryRepository healthHistoryRepository;
    private final MonitorRepository monitorRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<HealthHistoryDto> getHistoryByMonitorId(Long monitorId, String userEmail, int page, int size) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        // Ensure the monitor exists and belongs to the user
        Monitor monitor = monitorRepository.findByIdAndOwner(monitorId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found or unauthorized access"));

        Pageable pageable = PageRequest.of(page, size);
        Page<HealthHistory> historyPage = healthHistoryRepository.findByMonitorIdOrderByTimestampDesc(monitor.getId(), pageable);

        return historyPage.map(history -> HealthHistoryDto.builder()
                .id(history.getId())
                .status(history.getStatus().name())
                .statusCode(history.getStatusCode())
                .responseTime(history.getResponseTime())
                .errorMessage(history.getErrorMessage())
                .timestamp(history.getTimestamp())
                .build());
    }
}
