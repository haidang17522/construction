package com.construction.dto.response.health;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Individual subsystem health")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ComponentHealth {

    @Schema(description = "Component name", example = "Database")
    private String name;

    @Schema(description = "Health status", example = "UP")
    private String status;

    @Schema(description = "Optional message or detail", example = "Connected to Oracle DB successfully")
    private String message;

    @Schema(description = "Response time in ms", example = "45")
    private long responseTime;
}
