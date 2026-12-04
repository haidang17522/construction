package com.construction.controller.roles;


import com.construction.dao.model.Role;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.role.CreateRoleRequest;
import com.construction.dto.request.role.SearchRoleRequest;
import com.construction.dto.request.role.UpdateRoleRequest;
import com.construction.dto.response.RoleResponse;
import com.construction.service.roles.RoleService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Role", description = "Vai tro nguoi dung he thong")
public class RoleController {
    private final RoleService roleService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> doGetRole(SearchRoleRequest request) {
        PageResponse<RoleResponse, Role> response = roleService.findRoles(request);
        List<RoleResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{idHash}")
    public ResponseEntity<ApiResponse<RoleResponse>> doGetDetail(@PathVariable String idHash) {
        Long roleId = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(roleService.findById(roleId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> doCreateRole(@Valid @RequestBody CreateRoleRequest createRoleRequest) {
        roleService.insertRole(createRoleRequest);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateRole(@PathVariable String idHash,
                                                           @Valid @RequestBody UpdateRoleRequest updateRoleRequest) {
        Long roleId = HashIdUtil.decode(idHash);
        roleService.updateRole(roleId, updateRoleRequest);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/freeze")
    public ResponseEntity<ApiResponse<Void>> freezeRole(@PathVariable String idHash) {
        Long roleId = HashIdUtil.decode(idHash);
        roleService.freezeRole(roleId);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreRole(@PathVariable String idHash) {
        Long roleId = HashIdUtil.decode(idHash);
        roleService.restoreRole(roleId);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
