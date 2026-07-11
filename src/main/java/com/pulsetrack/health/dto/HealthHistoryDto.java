package com.pulsetrack.health.dto;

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
@Schema(description = "Representation of a single health check execution")
public class HealthHistoryDto {
    @Schema(description = "Unique identifier of the health history record", example = "50001")
    private Long id;
    @Schema(description = "Result of the health check", example = "UP")
    private String status;
    @Schema(description = "HTTP status code returned by the API", example = "200")
    private Integer statusCode;
    @Schema(description = "Time taken to respond in milliseconds", example = "142")
    private Long responseTime;
    @Schema(description = "Detailed error message if the check failed", example = "Connection refused")
    private String errorMessage;
    @Schema(description = "Timestamp when the check was executed")
    private LocalDateTime timestamp;
}
