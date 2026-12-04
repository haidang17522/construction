package com.construction.dto.request.permissions;

import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.PatternField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Module item with action permissions in the role permission update request")
public class PermissionModuleItem {
    @Schema(description = "Module id", example = "100901")
    @NotBlankField(fieldName = "id")
    private Long id;

    @Schema(description = "Module status", example = "ACTV or DLTD")
    @NotBlankField(fieldName = "relationStatus")
    @PatternField(regex = "ACTV|DLTD", fieldName = "relationStatus")
    private String relationStatus;

    @Schema(description = "List of action permissions of the module (optional)")
    @Valid
    private List<PermissionActionItem> actions;
}
