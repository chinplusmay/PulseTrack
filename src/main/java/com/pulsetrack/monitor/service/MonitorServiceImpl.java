package com.pulsetrack.monitor.service;

import com.pulsetrack.auth.UserRepository;
import com.pulsetrack.common.entity.User;
import com.pulsetrack.exception.ResourceNotFoundException;
import com.pulsetrack.exception.UnauthorizedException;
import com.pulsetrack.monitor.dto.CreateMonitorDto;
import com.pulsetrack.monitor.dto.MonitorDto;
import com.pulsetrack.monitor.dto.UpdateMonitorDto;
import com.pulsetrack.monitor.entity.Monitor;
import com.pulsetrack.monitor.mapper.MonitorMapper;
import com.pulsetrack.monitor.repository.MonitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MonitorServiceImpl implements MonitorService {

    private final MonitorRepository monitorRepository;
    private final UserRepository userRepository;
    private final MonitorMapper monitorMapper;

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Override
    @Transactional
    public MonitorDto createMonitor(CreateMonitorDto dto, String userEmail) {
        User user = getUserByEmail(userEmail);

        Monitor monitor = Monitor.builder()
                .name(dto.getName())
                .url(dto.getUrl())
                .httpMethod(dto.getHttpMethod())
                .expectedStatus(dto.getExpectedStatus())
                .expectedKeyword(dto.getExpectedKeyword())
                .timeout(dto.getTimeout())
                .headers(dto.getHeaders() != null ? new HashMap<>(dto.getHeaders()) : new HashMap<>())
                .monitoringInterval(dto.getMonitoringInterval())
                .enabled(dto.getEnabled() != null ? dto.getEnabled() : true)
                .owner(user)
                .build();

        monitor = monitorRepository.save(monitor);
        return monitorMapper.toDto(monitor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonitorDto> getAllMonitors(String userEmail) {
        User user = getUserByEmail(userEmail);
        List<Monitor> monitors = monitorRepository.findByOwner(user);
        return monitorMapper.toDtoList(monitors);
    }

    @Override
    @Transactional(readOnly = true)
    public MonitorDto getMonitorById(Long id, String userEmail) {
        User user = getUserByEmail(userEmail);
        Monitor monitor = monitorRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found or unauthorized access"));
        return monitorMapper.toDto(monitor);
    }

    @Override
    @Transactional
    public MonitorDto updateMonitor(Long id, UpdateMonitorDto dto, String userEmail) {
        User user = getUserByEmail(userEmail);
        Monitor monitor = monitorRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found or unauthorized access"));

        if (dto.getName() != null) monitor.setName(dto.getName());
        if (dto.getUrl() != null) monitor.setUrl(dto.getUrl());
        if (dto.getHttpMethod() != null) monitor.setHttpMethod(dto.getHttpMethod());
        if (dto.getExpectedStatus() != null) monitor.setExpectedStatus(dto.getExpectedStatus());
        if (dto.getExpectedKeyword() != null) monitor.setExpectedKeyword(dto.getExpectedKeyword());
        if (dto.getTimeout() != null) monitor.setTimeout(dto.getTimeout());
        if (dto.getHeaders() != null) monitor.setHeaders(new HashMap<>(dto.getHeaders()));
        if (dto.getMonitoringInterval() != null) monitor.setMonitoringInterval(dto.getMonitoringInterval());
        if (dto.getEnabled() != null) monitor.setEnabled(dto.getEnabled());

        monitor = monitorRepository.save(monitor);
        return monitorMapper.toDto(monitor);
    }

    @Override
    @Transactional
    public void deleteMonitor(Long id, String userEmail) {
        User user = getUserByEmail(userEmail);
        Monitor monitor = monitorRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found or unauthorized access"));
        monitorRepository.delete(monitor);
    }
}
