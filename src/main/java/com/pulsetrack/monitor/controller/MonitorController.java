package com.pulsetrack.monitor.controller;

import com.pulsetrack.common.dto.ApiResponse;
import com.pulsetrack.monitor.dto.CreateMonitorDto;
import com.pulsetrack.monitor.dto.MonitorDto;
import com.pulsetrack.health.dto.HealthHistoryDto;
import com.pulsetrack.health.service.HealthHistoryService;
import com.pulsetrack.monitor.dto.UpdateMonitorDto;
import com.pulsetrack.monitor.service.MonitorService;
import org.springframework.data.domain.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/monitors")
@RequiredArgsConstructor
@Tag(name = "Monitors", description = "Endpoints for managing API monitors")
public class MonitorController {

    private final MonitorService monitorService;
    private final HealthHistoryService healthHistoryService;

    @PostMapping
    @Operation(summary = "Create a new monitor", description = "Creates a new API monitor and starts the scheduled health checks.")
    public ResponseEntity<ApiResponse<MonitorDto>> createMonitor(
            @Valid @RequestBody CreateMonitorDto request,
            @AuthenticationPrincipal UserDetails userDetails) {
        MonitorDto response = monitorService.createMonitor(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.<MonitorDto>builder()
                .success(true)
                .message("Monitor created successfully")
                .data(response)
                .build());
    }

    @GetMapping
    @Operation(summary = "Get all monitors", description = "Retrieves all monitors belonging to the currently authenticated user.")
    public ResponseEntity<ApiResponse<List<MonitorDto>>> getAllMonitors(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<MonitorDto> response = monitorService.getAllMonitors(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.<List<MonitorDto>>builder()
                .success(true)
                .message("Monitors retrieved successfully")
                .data(response)
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a monitor by ID", description = "Retrieves the details of a specific monitor.")
    public ResponseEntity<ApiResponse<MonitorDto>> getMonitorById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        MonitorDto response = monitorService.getMonitorById(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.<MonitorDto>builder()
                .success(true)
                .message("Monitor retrieved successfully")
                .data(response)
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a monitor", description = "Updates an existing monitor's configuration.")
    public ResponseEntity<ApiResponse<MonitorDto>> updateMonitor(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMonitorDto request,
            @AuthenticationPrincipal UserDetails userDetails) {
        MonitorDto response = monitorService.updateMonitor(id, request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.<MonitorDto>builder()
                .success(true)
                .message("Monitor updated successfully")
                .data(response)
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a monitor", description = "Permanently deletes a monitor and all its associated health history and incidents.")
    public ResponseEntity<ApiResponse<Void>> deleteMonitor(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        monitorService.deleteMonitor(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Monitor deleted successfully")
                .build());
    }

    @GetMapping("/{id}/history")
    @Tag(name = "Health History")
    @Operation(summary = "Get monitor health history", description = "Retrieves paginated health check history for a specific monitor.")
    public ResponseEntity<ApiResponse<Page<HealthHistoryDto>>> getMonitorHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails) {
        Page<HealthHistoryDto> response = healthHistoryService.getHistoryByMonitorId(id, userDetails.getUsername(), page, size);
        return ResponseEntity.ok(ApiResponse.<Page<HealthHistoryDto>>builder()
                .success(true)
                .message("Monitor history retrieved successfully")
                .data(response)
                .build());
    }
}
