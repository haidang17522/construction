package com.construction.dto.response;

import com.construction.dto.response.permissions.PermissionActionResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response payload representing a hierarchical menu or module item for UI navigation")
public class MenuResponse {
    @Schema(description = "Default module name", example = "User Management")
    private String moduleName;

    @Schema(description = "Module icon encoded as Base64 string of an SVG image, used for rendering UI icons.")
    private String icon;

    @Schema(description = "Unique identifier of the module", example = "101")
    private Long moduleId;

    @Schema(description = "Identifier of the parent module (null or 0 if it is a root module)", example = "0")
    private Long parentId;

    @Schema(description = "Unique module code used for UI routing or permission checking", example = "USER_MGMT")
    private String code;

    @Schema(description = "Checked or Unchecked", example = "Y or N")
    private String isChecked;

    @Schema(description = "List of action permissions (e.g. Xem chi tiết, Tạo mới...) of the module")
    private List<PermissionActionResponse> actions;

    @Schema(description = "List of child modules (sub-menus) under this module")
    private List<MenuResponse> subModuleList;

    private int sortOrder;

    public MenuResponse(MenuResponse other) {
        this.moduleName = other.moduleName;
        this.moduleId = other.moduleId;
        this.parentId = other.parentId;
        this.code = other.code;
        this.sortOrder = other.sortOrder;
    }
}
