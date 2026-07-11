package com.pulsetrack.incident.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Representation of an API downtime incident")
public class IncidentDto {
    @Schema(description = "Unique identifier of the incident", example = "101")
    private Long id;
    @Schema(description = "ID of the affected monitor", example = "1")
    private Long monitorId;
    @Schema(description = "Name of the affected monitor", example = "Production API")
    private String monitorName;
    @Schema(description = "Current status of the incident", example = "OPEN")
    private String status;
    @Schema(description = "Reason for the failure", example = "503 Service Unavailable")
    private String reason;
    @Schema(description = "When the incident started")
    private LocalDateTime startTime;
    @Schema(description = "When the incident was resolved")
    private LocalDateTime endTime;
    @Schema(description = "Total downtime in seconds", example = "180")
    private Long downtimeDuration;
}
