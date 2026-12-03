package com.construction.dao.mapper;

import com.construction.dao.model.RolePermission;
import org.apache.ibatis.annotations.Param;

public interface RolePermissionMapper {
    int insert(@Param("rolePermission") RolePermission rolePermission);
    void deleteByModuleIdAndRoleId(@Param("moduleId") Long moduleId, @Param("roleId") Long roleId);
    void deleteByModuleIdAndActionCode(@Param("moduleId") Long moduleId,
                                       @Param("actionCode") String actionCode,
                                       @Param("roleId") Long roleId);
}
