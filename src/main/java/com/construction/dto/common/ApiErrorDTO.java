package com.construction.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class dùng để trace lỗi khi cần
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(name = "TraceDto", description = "TraceDto Error Response")
public class ApiErrorDTO {
    @Schema(description = "error field/data ")
    private String target;
    @Schema(description = "Trace message (for tracing)")
    private String traceMessage;
}
