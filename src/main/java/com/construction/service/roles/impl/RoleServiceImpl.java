package com.construction.service.roles.impl;

import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.*;
import com.construction.dao.model.Permission;
import com.construction.dao.model.Role;
import com.construction.dao.model.RolePermission;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.role.CreateRoleRequest;
import com.construction.dto.request.role.SearchRoleRequest;
import com.construction.dto.request.role.UpdateRoleRequest;
import com.construction.dto.response.RoleResponse;
import com.construction.exception.BusinessException;
import com.construction.service.roles.RoleService;
import com.construction.transformation.RoleMapperStruct;
import com.construction.utils.AuthUtils;
import com.construction.utils.HashIdUtil;
import com.construction.utils.PagingUtils;
import com.construction.utils.TraceUtil;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final RoleMapper roleMapper;
    private final RoleMapperStruct roleMapperStruct;
    private final PagingDelegate pagingDelegate;
    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final ApiPermissionMapper apiPermissionMapper;
    private final UserMapper userMapper;

    private static final String DEFAULT_ORDER_BY = "UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("code", "CODE"),
            Map.entry("name", "NAME"),
            Map.entry("description", "DESCRIPTION"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public List<RoleResponse> findByUserId(Long userId) {
        List<Role> roles = roleMapper.findByUserId(userId);
        return roleMapperStruct.toDTOList(roles);
    }

    @Override
    public PageResponse<RoleResponse, Role> findRoles(SearchRoleRequest request) {
        Map<String, Object> params = request.toMap();

        boolean hasPageNum = request.getPageNum() != null;
        boolean hasPageSize = request.getPageSize() != null;

        if (hasPageNum != hasPageSize) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }
        try {
            String orderBy = PagingUtils.buildOrderBy(
                    request.getSort(),
                    DEFAULT_ORDER_BY,
                    SORT_FIELD_MAP
            );

            if (request.getFocusId() != null && hasPageNum) {
                Map<String, Object> focusParams = new HashMap<>(params);
                focusParams.put("orderBy", orderBy);
                focusParams.put("focusId", HashIdUtil.decode(request.getFocusId()));
                Integer rn = roleMapper.findRowNumberOfId(focusParams);
                if (rn != null) {
                    request.setPageNum((int) Math.ceil((double) rn / request.getPageSize()));
                }
            }

            if (hasPageNum) {
                pagingDelegate.startPage(request.getPageNum(), request.getPageSize());
            }

            if (StringUtils.isNotBlank(orderBy)) {
                PageMethod.orderBy(orderBy);
            }

            List<Role> roles = roleMapper.findDynamicRoles(params);

            if (CollectionUtils.isEmpty(roles)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<Role> pageInfo = null;

            if (hasPageNum)
                pageInfo = new PageInfo<>(roles);

            List<RoleResponse> responseList = roleMapperStruct.toDTOList(roles);

            PageResponse<RoleResponse, Role> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> RoleServiceImpl.findRoles()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public RoleResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<Role> roles = roleMapper.findDynamicRoles(map);
        if (!CollectionUtils.isEmpty(roles) && roles.size() == 1) {
            return roleMapperStruct.toDTO(roles.get(0));
        }
        throw new BusinessException(ErrorCode.CMN_NO_RESULT);
    }

    @Override
    public RoleResponse findActiveById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        return getRoleResponse(map);
    }

    @Override
    public RoleResponse findActiveByCode(String code) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", code);
        return getRoleResponse(map);
    }

    private RoleResponse getRoleResponse(Map<String, Object> map) {
        map.put("status", BaseStatus.ACTV);
        List<Role> roles = roleMapper.findDynamicRoles(map);
        if (!CollectionUtils.isEmpty(roles) && roles.size() == 1) {
            return roleMapperStruct.toDTO(roles.get(0));
        }
        throw new BusinessException(ErrorCode.CMN_NO_RESULT);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertRole(CreateRoleRequest roleRequest) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", roleRequest.getCode());
        long count = roleMapper.countDynamicRoles(map);
        if (count > 0) {
            throw new BusinessException(ErrorCode.CMN_DATA_EXISTS);
        }

        Role role = roleMapperStruct.toEntity(roleRequest);
        role.setStatus(BaseStatus.ACTV);
        int row = roleMapper.insertRole(role);
        log.info("[{}]>>> Inserted role with id: {}, affected rows: {}", TraceUtil.getRequestId(), role.getId(), row);

        // insert thêm quyền vào api golbal cho role
        Permission permission = permissionMapper.findPermissionByModuleCode(AppConstants.GLOBAL_MODULE_CODE);
        if(permission == null) {
            throw new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
        }

        RolePermission rolePermission = new RolePermission();
        rolePermission.setRoleId(role.getId());
        rolePermission.setPermissionId(permission.getId());
        rolePermissionMapper.insert(rolePermission);

        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long roleId, UpdateRoleRequest request) {
        Role role = roleMapperStruct.toEntity(request);
        role.setId(roleId);

        int affectedRows = roleMapper.updateRoles(role);

        log.info(
            "[{}]>>> Updated role with id: {}, affected rows: {}",
            TraceUtil.getRequestId(),
            roleId,
            affectedRows
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeRole(Long roleId) {
        Role role = getRoleOrThrow(roleId);

        if (BaseStatus.FRZU.equals(role.getStatus())) {
            log.warn("[{}]>>> RoleServiceImpl.freezeRole: Role {} already frozen, current status={}<<<", TraceUtil.getRequestId(), roleId, role.getStatus());
            throw new BusinessException(MgmtErrorCode.ROLE_ALREADY_FROZEN);
        }

        if (!BaseStatus.ACTV.equals(role.getStatus())) {
            log.warn("[{}]>>> RoleServiceImpl.freezeRole: Role {} cannot be frozen, current status={}<<<", TraceUtil.getRequestId(), roleId, role.getStatus());
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        long assignedUserCount = userMapper.countUserActiveByRoleId(Map.of("roleId", roleId));
        if (assignedUserCount > 0) {
            log.warn("[{}]>>> RoleServiceImpl.freezeRole: Role {} assigned to {} active user(s), cannot freeze<<<", TraceUtil.getRequestId(), roleId, assignedUserCount);
            throw new BusinessException(MgmtErrorCode.ROLE_ASSIGNED_TO_USER);
        }

        role.setStatus(BaseStatus.FRZU);
        role.setUpdatedBy(AuthUtils.getUserId());
        roleMapper.updateRoles(role);

        log.warn("[{}]>>> RoleServiceImpl.freezeRole: Role {} frozen successfully<<<", TraceUtil.getRequestId(), roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreRole(Long roleId) {
        Role role = getRoleOrThrow(roleId);

        if (BaseStatus.ACTV.equals(role.getStatus())) {
            log.warn("[{}]>>> RoleServiceImpl.restoreRole: Role {} already active, current status={}<<<", TraceUtil.getRequestId(), roleId, role.getStatus());
            throw new BusinessException(MgmtErrorCode.ROLE_ALREADY_ACTIVE);
        }

        if (!BaseStatus.FRZU.equals(role.getStatus())) {
            log.warn("[{}]>>> RoleServiceImpl.restoreRole: Role {} cannot be restored, current status={}<<<", TraceUtil.getRequestId(), roleId, role.getStatus());
            throw new BusinessException(MgmtErrorCode.ROLE_NOT_FROZEN);
        }

        role.setStatus(BaseStatus.ACTV);
        role.setUpdatedBy(AuthUtils.getUserId());
        roleMapper.updateRoles(role);

        log.warn("[{}]>>> RoleServiceImpl.restoreRole: Role {} restored successfully<<<", TraceUtil.getRequestId(), roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getActionCodes(String moduleCode) {
        List<String> roles = AuthUtils.getUserRoles();
        if (CollectionUtils.isEmpty(roles)) {
            return Collections.emptyList();
        }
        try {
            return apiPermissionMapper.findActionCodesByRolesAndModuleCode(roles, moduleCode);
        } catch (Exception e) {
            log.error(">>> AuthUtils.getRoles() ERROR: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private Role getRoleOrThrow(Long roleId) {
        Map<String, Object> params = Map.of("id", roleId);

        Role role = roleMapper.findByDynamicRole(params);

        if (role == null) {
            throw new BusinessException(ErrorCode.CMN_NO_RESULT);
        }

        return role;
    }
}
