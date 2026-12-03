package com.construction.dto.request.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "User status request")
public class UpdateUserStatusRequest {
    @Schema(description = "Date user update (ISO-8601)", example = "2025-09-27T14:32:10")
    private LocalDateTime updatedDate;
}
