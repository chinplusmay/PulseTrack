package com.pulsetrack.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Aggregated dashboard statistics for a user's monitors")
public class DashboardResponse {
    @Schema(description = "Total number of monitors configured", example = "10")
    private long totalApis;
    @Schema(description = "Number of monitors currently healthy", example = "9")
    private long healthyApis;
    @Schema(description = "Number of monitors currently failing checks", example = "1")
    private long downApis;
    @Schema(description = "Global average response time across all monitors in ms", example = "142.5")
    private Double averageResponseTime;
    @Schema(description = "Total number of historical health checks executed", example = "5432")
    private long totalHealthChecks;
    @Schema(description = "Total number of incidents created today", example = "2")
    private long todaysIncidents;
    @Schema(description = "Overall uptime percentage across all monitors", example = "99.98")
    private Double overallUptimePercentage;
    @Schema(description = "Total number of unresolved incidents", example = "1")
    private long openIncidents;
}
