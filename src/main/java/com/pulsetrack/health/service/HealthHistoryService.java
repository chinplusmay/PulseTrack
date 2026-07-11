package com.pulsetrack.health.service;

import com.pulsetrack.health.dto.HealthHistoryDto;
import org.springframework.data.domain.Page;

public interface HealthHistoryService {
    Page<HealthHistoryDto> getHistoryByMonitorId(Long monitorId, String userEmail, int page, int size);
}
