package com.pulsetrack.monitor.mapper;

import com.pulsetrack.monitor.dto.MonitorDto;
import com.pulsetrack.monitor.entity.Monitor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MonitorMapper {

    public MonitorDto toDto(Monitor monitor) {
        if (monitor == null) {
            return null;
        }

        return MonitorDto.builder()
                .id(monitor.getId())
                .name(monitor.getName())
                .url(monitor.getUrl())
                .httpMethod(monitor.getHttpMethod())
                .expectedStatus(monitor.getExpectedStatus())
                .expectedKeyword(monitor.getExpectedKeyword())
                .timeout(monitor.getTimeout())
                .headers(monitor.getHeaders())
                .monitoringInterval(monitor.getMonitoringInterval())
                .enabled(monitor.getEnabled())
                .createdAt(monitor.getCreatedAt())
                .updatedAt(monitor.getUpdatedAt())
                .build();
    }

    public List<MonitorDto> toDtoList(List<Monitor> monitors) {
        if (monitors == null) {
            return null;
        }

        List<MonitorDto> list = new ArrayList<>(monitors.size());
        for (Monitor monitor : monitors) {
            list.add(toDto(monitor));
        }
        return list;
    }
}
