package com.pulsetrack.dashboard.controller;

import com.pulsetrack.common.dto.ApiResponse;
import com.pulsetrack.dashboard.dto.DashboardResponse;
import com.pulsetrack.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Endpoints for aggregated dashboard statistics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Get aggregated dashboard statistics", description = "Retrieves high-level performance and health metrics for the authenticated user's monitors.")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboardData(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        DashboardResponse response = dashboardService.getDashboardData(userDetails.getUsername());
        
        return ResponseEntity.ok(ApiResponse.<DashboardResponse>builder()
                .success(true)
                .message("Dashboard data retrieved successfully")
                .data(response)
                .build());
    }
}
