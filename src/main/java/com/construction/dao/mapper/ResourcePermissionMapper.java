package com.construction.dao.mapper;

import com.construction.dao.model.ResourcePermission;
import com.construction.info.ResourcePermissionInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ResourcePermissionMapper {

    /**
     * Lấy danh sách permission của một resource (lazy load)
     *
     * @param resourceId ID của resource
     * @return Danh sách quyền thuộc resource
     */
    List<ResourcePermission> getPermissionsByResourceId(@Param("resourceId") Long resourceId);

    List<ResourcePermissionInfo> findPermissionsWithResourceByUsername(@Param("username") String username);

    List<ResourcePermissionInfo> findPermissionsWithResourceByUserId(@Param("userId") String userId,
                                                                     @Param("roleId") String roleId);


}
