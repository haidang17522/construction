package com.construction.dto.response.permissions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Action permission of a module")
public class PermissionActionResponse {
    @Schema(description = "Action code", example = "VIEW")
    private String actionCode;

    @Schema(description = "Action name", example = "Xem chi tiết")
    private String actionName;

    @Schema(description = "Checked or Unchecked", example = "Y or N")
    private String isChecked;
}
