package com.construction.dao.mapper;

import com.construction.dao.model.RoleResource;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ResourceMapper {
    List<RoleResource> getResourcesByRoleIds(@Param("roleIds") List<Long> roleIds);

    List<RoleResource> getAllResources();

    int countResourceByIds(@Param("ids") List<Long> ids);

    List<Long> findModuleIdsWithParents(@Param("ids") List<Long> ids);
}
