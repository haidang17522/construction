package com.construction.dto.response.permissions;

import com.construction.dto.response.MenuResponse;
import com.construction.dto.response.RoleResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thong tin phan quyen")
public class PermissionDetailResponse {
    @Schema(description = "Thông tin Role")
    private RoleResponse role;

    @Schema(description = "Danh sach module")
    private List<MenuResponse> moduleList;
}
