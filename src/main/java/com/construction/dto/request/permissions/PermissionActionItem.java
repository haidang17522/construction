package com.construction.dto.request.permissions;

import com.construction.validation.annotation.PatternField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Action permission item of a module")
public class PermissionActionItem {
    @Schema(description = "Action code", example = "VIEW")
    private String actionCode;

    @Schema(description = "Action status", example = "ACTV or DLTD")
    @PatternField(regex = "ACTV|DLTD", fieldName = "relationStatus")
    private String relationStatus;
}
