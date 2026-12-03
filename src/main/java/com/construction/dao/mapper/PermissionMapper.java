package com.construction.dao.mapper;

import com.construction.dao.model.ModulePermissionAction;
import com.construction.dao.model.Permission;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface PermissionMapper {
    Permission findPermissionByCondition(@Param("condition") Map<String, Object> condition);
    Permission findPermissionByModuleCode(@Param("moduleCode") String moduleCode);
    boolean existsUserPermissionForModuleTree(@Param("username") String username,
                                              @Param("rootCodes") List<String> rootCodes);
    List<ModulePermissionAction> findActionsByRoleId(@Param("roleId") Long roleId);
    List<ModulePermissionAction> findActionsByRoleIds(@Param("roleIds") List<Long> roleIds);
    List<Permission> findPermissionsByModuleId(@Param("moduleId") Long moduleId);
}
