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
@Schema(description = "Payload for creating a new API monitor")
public class CreateMonitorDto {

    @Schema(description = "Human readable name for the monitor", example = "Production API")
    @NotBlank(message = "Name is required")
    private String name;

    @Schema(description = "The fully qualified URL to monitor", example = "https://api.example.com/health")
    @NotBlank(message = "URL is required")
    @org.hibernate.validator.constraints.URL(message = "Must be a valid URL")
    private String url;

    @Schema(description = "HTTP method to use for the check", example = "GET")
    @NotNull(message = "HTTP Method is required")
    private HttpMethod httpMethod;

    @Schema(description = "The expected HTTP response status code to consider the API healthy", example = "200")
    @NotNull(message = "Expected Status is required")
    @Min(value = 100, message = "Status must be at least 100")
    @Max(value = 599, message = "Status must be at most 599")
    private Integer expectedStatus;

    @Schema(description = "Optional keyword that must be present in the response body", example = "{\"status\":\"ok\"}")
    private String expectedKeyword;

    @Schema(description = "Timeout in milliseconds before considering the check failed", example = "5000")
    @NotNull(message = "Timeout is required")
    @Min(value = 1, message = "Timeout must be greater than 0")
    private Integer timeout;

    @Schema(description = "Optional HTTP headers to send with the request", example = "{\"Authorization\": \"Bearer token\"}")
    private Map<String, String> headers;

    @Schema(description = "How often to check the API, in minutes", example = "5")
    @NotNull(message = "Monitoring Interval is required")
    @Min(value = 1, message = "Monitoring interval must be at least 1")
    private Integer monitoringInterval;

    @Schema(description = "Whether the monitor should be actively checked", example = "true")
    private Boolean enabled;
}
