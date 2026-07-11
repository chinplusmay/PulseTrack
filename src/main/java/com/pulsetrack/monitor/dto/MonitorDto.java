package com.pulsetrack.monitor.dto;

import com.pulsetrack.common.enums.HttpMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Representation of an API Monitor")
public class MonitorDto {
    @Schema(description = "Unique identifier of the monitor", example = "1")
    private Long id;
    @Schema(description = "Human readable name", example = "Production API")
    private String name;
    @Schema(description = "URL being monitored", example = "https://api.example.com/health")
    private String url;
    @Schema(description = "HTTP Method used", example = "GET")
    private HttpMethod httpMethod;
    @Schema(description = "Expected HTTP status", example = "200")
    private Integer expectedStatus;
    @Schema(description = "Expected keyword in response", example = "ok")
    private String expectedKeyword;
    @Schema(description = "Timeout in milliseconds", example = "5000")
    private Integer timeout;
    @Schema(description = "Configured headers")
    private Map<String, String> headers;
    @Schema(description = "Interval in minutes", example = "5")
    private Integer monitoringInterval;
    @Schema(description = "Is monitor currently enabled", example = "true")
    private Boolean enabled;
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
