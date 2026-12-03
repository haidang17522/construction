package com.construction.service.roles;

import com.construction.dao.model.Role;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.role.CreateRoleRequest;
import com.construction.dto.request.role.SearchRoleRequest;
import com.construction.dto.request.role.UpdateRoleRequest;
import com.construction.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {
    List<RoleResponse> findByUserId(Long userId);
    PageResponse<RoleResponse, Role> findRoles(SearchRoleRequest request);
    RoleResponse findById(Long id);
    RoleResponse findActiveById(Long id);
    RoleResponse findActiveByCode(String code);
    Long insertRole(CreateRoleRequest roleRequest);
    void updateRole(Long id, UpdateRoleRequest roleRequest);
    void freezeRole(Long roleId);
    void restoreRole(Long roleId);

    List<String> getActionCodes(String moduleCode);
}
