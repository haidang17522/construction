package com.construction.service.permissions;

import com.construction.dto.request.permissions.PermissionUpdateRequest;
import com.construction.dto.response.permissions.PermissionDetailResponse;
import com.seatech.cmp.mgmtservice.application.dto.request.permissions.PermissionUpdateRequest;
import com.seatech.cmp.mgmtservice.application.dto.response.permissions.PermissionDetailResponse;

import java.util.List;

public interface PermissionService {
    PermissionDetailResponse getPermissionDetailByRoleId(Long roleId);

    List<String> getActionsByModuleCode(String moduleCode);

    void updatePermission(Long roleId, PermissionUpdateRequest permissionUpdateRequest);
}
