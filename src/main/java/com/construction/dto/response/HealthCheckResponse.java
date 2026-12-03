package com.construction.dto.response;

import com.construction.dto.response.health.ComponentHealth;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Schema(description = "Health check response")
@Data
public class HealthCheckResponse {

    @Schema(description = "Overall application status", example = "UP")
    private String status; // UP, DOWN, DEGRADED

    @Schema(description = "List of subsystem health results")
    private List<ComponentHealth> components;

    @Schema(description = "Timestamp of health check", example = "2025-10-15T12:00:00Z")
    private Instant timestamp;
}
