package com.construction.service.roleresource;

import com.construction.dao.model.RoleResource;

import java.util.List;

public interface RoleResourceService {
    List<RoleResource> getAvailableResourceByRoles(List<Long> roleIds);

    List<RoleResource> getAllResources();
}
