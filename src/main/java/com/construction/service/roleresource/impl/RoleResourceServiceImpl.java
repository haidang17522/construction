package com.construction.service.roleresource.impl;

import com.construction.dao.mapper.ResourceMapper;
import com.construction.dao.model.RoleResource;
import com.construction.service.roleresource.RoleResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
@Slf4j
@RequiredArgsConstructor
public class RoleResourceServiceImpl implements RoleResourceService {

    private final ResourceMapper resourceMapper;

    @Override
    public List<RoleResource> getAvailableResourceByRoles(List<Long> roleIds) {
        return resourceMapper.getResourcesByRoleIds(roleIds);
    }

    @Override
    public List<RoleResource> getAllResources() {
        return resourceMapper.getAllResources();
    }
}
