package com.pulsetrack.monitor.dto;

import com.pulsetrack.common.enums.HttpMethod;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payload for updating an existing API monitor")
public class UpdateMonitorDto {

    @Schema(description = "New human readable name", example = "Production API (Updated)")
    private String name;

    @Schema(description = "New fully qualified URL", example = "https://api.example.com/health")
    @org.hibernate.validator.constraints.URL(message = "Must be a valid URL")
    private String url;

    @Schema(description = "New HTTP method", example = "POST")
    private HttpMethod httpMethod;

    @Schema(description = "New expected HTTP status code", example = "201")
    @Min(value = 100, message = "Status must be at least 100")
    @Max(value = 599, message = "Status must be at most 599")
    private Integer expectedStatus;

    @Schema(description = "New expected keyword in response body", example = "ready")
    private String expectedKeyword;

    @Schema(description = "New timeout in milliseconds", example = "8000")
    @Min(value = 1, message = "Timeout must be greater than 0")
    private Integer timeout;

    @Schema(description = "New headers to send with the request")
    private Map<String, String> headers;

    @Schema(description = "New checking interval in minutes", example = "10")
    @Min(value = 1, message = "Monitoring interval must be at least 1")
    private Integer monitoringInterval;

    @Schema(description = "Whether to enable or disable the monitor", example = "false")
    private Boolean enabled;
}
