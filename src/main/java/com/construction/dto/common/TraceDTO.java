package com.construction.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Trace information")
public class TraceDTO {
    @Schema(description = "Request ID", example = "REQ-123456")
    private String requestId;

    @Schema(description = "Languague", example = "vi_VN")
    private String language;

    @Schema(description = "Trace ID for uniq business flow", example = "CIF-251010-081024-ANYFBI")
    private String traceId;

    @Schema(description = "Request time", example = "2025-10-10T09:30:00Z")
    private LocalDateTime requestTime;

}
