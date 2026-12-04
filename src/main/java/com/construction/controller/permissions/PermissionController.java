package com.construction.controller.permissions;

import com.construction.dto.common.ApiResponse;
import com.construction.dto.request.permissions.PermissionUpdateRequest;
import com.construction.dto.response.permissions.PermissionDetailResponse;
import com.construction.service.permissions.PermissionService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/v1/permissions")
@RequiredArgsConstructor
@Tag(name = "Permission Controller", description = "Quan ly phan quyen he thong")
public class PermissionController {
    private final PermissionService permissionService;

    @GetMapping("/{roleIdHash}")
    public ResponseEntity<ApiResponse<PermissionDetailResponse>> getPermissionDetail(
            @PathVariable String roleIdHash) {
        Long roleId = HashIdUtil.decode(roleIdHash);
        return ResponseEntity.ok(
                ApiResponse.success(permissionService.getPermissionDetailByRoleId(roleId)));

    }

    @GetMapping("/{moduleCode}/my-actions")
    public ResponseEntity<ApiResponse<Object>> getMyActions(@PathVariable String moduleCode) {
        return ResponseEntity.ok(ApiResponse.success(permissionService.getActionsByModuleCode(moduleCode)));
    }

    @PutMapping("/{roleIdHash}")
    public ResponseEntity<ApiResponse<Void>> updatePermission(
            @PathVariable String roleIdHash,
            @Valid @RequestBody PermissionUpdateRequest permissionUpdateRequest) {
        Long roleId = HashIdUtil.decode(roleIdHash);
        permissionService.updatePermission(roleId, permissionUpdateRequest);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
