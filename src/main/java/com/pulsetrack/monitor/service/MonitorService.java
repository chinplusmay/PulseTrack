package com.pulsetrack.monitor.service;

import com.pulsetrack.monitor.dto.CreateMonitorDto;
import com.pulsetrack.monitor.dto.MonitorDto;
import com.pulsetrack.monitor.dto.UpdateMonitorDto;

import java.util.List;

public interface MonitorService {
    MonitorDto createMonitor(CreateMonitorDto createMonitorDto, String userEmail);
    List<MonitorDto> getAllMonitors(String userEmail);
    MonitorDto getMonitorById(Long id, String userEmail);
    MonitorDto updateMonitor(Long id, UpdateMonitorDto updateMonitorDto, String userEmail);
    void deleteMonitor(Long id, String userEmail);
}
