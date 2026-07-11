package com.pulsetrack.incident.service;

import com.pulsetrack.incident.dto.IncidentDto;
import com.pulsetrack.monitor.entity.Monitor;

import java.util.List;

public interface IncidentService {
    void handleFailure(Monitor monitor, String reason);
    void handleRecovery(Monitor monitor);
    List<IncidentDto> getAllIncidents(String userEmail);
}
