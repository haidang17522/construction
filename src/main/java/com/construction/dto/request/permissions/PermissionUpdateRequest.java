package com.construction.dto.request.permissions;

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
@Schema(description = "Yeu cau cap nhat phan quyen vai tro")
public class PermissionUpdateRequest {
    @Schema(description = "List module of the role with action permissions")
    @Valid
    private List<PermissionModuleItem> moduleIds;
}
