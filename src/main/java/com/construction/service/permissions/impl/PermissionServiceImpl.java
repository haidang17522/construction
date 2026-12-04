package com.construction.service.permissions.impl;

import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.constant.PermissionAction;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.PermissionMapper;
import com.construction.dao.mapper.ResourceMapper;
import com.construction.dao.mapper.RolePermissionMapper;
import com.construction.dao.model.ModulePermissionAction;
import com.construction.dao.model.Permission;
import com.construction.dao.model.RolePermission;
import com.construction.dao.model.RoleResource;
import com.construction.dto.request.permissions.PermissionActionItem;
import com.construction.dto.request.permissions.PermissionModuleItem;
import com.construction.dto.request.permissions.PermissionUpdateRequest;
import com.construction.dto.request.role.UpdateRoleRequest;
import com.construction.dto.response.MenuResponse;
import com.construction.dto.response.RoleResponse;
import com.construction.dto.response.permissions.PermissionActionResponse;
import com.construction.dto.response.permissions.PermissionDetailResponse;
import com.construction.exception.BusinessException;
import com.construction.service.permissions.PermissionService;
import com.construction.service.roleresource.RoleResourceService;
import com.construction.service.roles.RoleService;
import com.construction.transformation.RoleResourceMapperStruct;
import com.construction.utils.MenuUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    private static final String ACTION_ALL = PermissionAction.ALL.getCode();
    private static final String DEFAULT_ACTION_ACCESS = PermissionAction.VIEW.getCode();

    private final RoleService roleService;
    private final RoleResourceService roleResourceService;
    private final RoleResourceMapperStruct roleResourceMapperStruct;
    private final ResourceMapper resourceMapper;
    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public PermissionDetailResponse getPermissionDetailByRoleId(Long roleId) {
        RoleResponse role = roleService.findActiveById(roleId);
        if (role == null) {
            throw new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
        }

        List<MenuResponse> moduleTree = buildSelectedMenuTreeByRole(roleId);

        PermissionDetailResponse response = new PermissionDetailResponse();
        response.setRole(role);
        response.setModuleList(moduleTree);

        return response;
    }

    @Override
    public List<String> getActionsByModuleCode(String moduleCode) {
        return roleService.getActionCodes(moduleCode);
    }

    @Override
    @CacheEvict(value = "userPermissions", allEntries = true)
    @Transactional(rollbackFor = Exception.class, transactionManager = "cmsTransactionManager")
    public void updatePermission(Long roleId, PermissionUpdateRequest request) {
        RoleResponse role = roleService.findActiveById(roleId);
        if (role == null) {
            throw new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
        }

        if (request.getModuleIds() == null || request.getModuleIds().isEmpty()) {
            return;
        }

        List<PermissionModuleItem> moduleItems = request.getModuleIds();

        Set<Long> ids = moduleItems.stream()
                .map(PermissionModuleItem::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        int count = resourceMapper.countResourceByIds(ids.stream().toList());
        if (count != ids.size()) {
            throw new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
        }

        Set<Long> requestedActiveIds = moduleItems.stream()
                .filter(item -> BaseStatus.ACTV.equals(item.getRelationStatus()))
                .map(PermissionModuleItem::getId)
                .collect(Collectors.toSet());
        Set<Long> requestedDeletedIds = moduleItems.stream()
                .filter(item -> BaseStatus.DLTD.equals(item.getRelationStatus()))
                .map(PermissionModuleItem::getId)
                .collect(Collectors.toSet());

        requestedActiveIds = findActiveIdsWithParentModuleIds(requestedActiveIds);
        requestedDeletedIds.removeAll(requestedActiveIds);

        // Trigger update role
        UpdateRoleRequest updateRoleRequest = new UpdateRoleRequest();
        updateRoleRequest.setName(role.getName());
        updateRoleRequest.setDescription(role.getDescription());
        roleService.updateRole(roleId, updateRoleRequest);

        syncPermission(
                roleId,
                requestedActiveIds,
                requestedDeletedIds,
                buildModuleActionMap(moduleItems, BaseStatus.ACTV),
                buildModuleActionMap(moduleItems, BaseStatus.DLTD)
        );
    }

    private List<MenuResponse> buildSelectedMenuTreeByRole(Long roleId) {
        List<RoleResource> selectedResources =
                roleResourceService.getAvailableResourceByRoles(List.of(roleId));

        List<RoleResource> allResources = roleResourceService.getAllResources();
        List<MenuResponse> menus = roleResourceMapperStruct.toMenuResponses(allResources);

        // Mark selected menu
        Set<Long> selectedResourceIds = selectedResources.stream().map(RoleResource::getId).collect(
                Collectors.toSet());

        menus.forEach(menu -> {
            boolean isSelected = selectedResourceIds.contains(menu.getModuleId());
            menu.setIsChecked(isSelected ? AppConstants.YES_FLAG : AppConstants.NO_FLAG);
        });

        // Build action permissions of every module for the role
        Map<Long, List<PermissionActionResponse>> moduleActionMap = permissionMapper
                .findActionsByRoleId(roleId)
                .stream()
                .collect(Collectors.groupingBy(
                        ModulePermissionAction::getModuleId,
                        LinkedHashMap::new,
                        Collectors.mapping(roleResourceMapperStruct::toActionResponse, Collectors.toList())
                ));

        menus.forEach(menu -> {
            List<PermissionActionResponse> actions = moduleActionMap.get(menu.getModuleId());
            if (isActionBased(actions)) {
                menu.setActions(actions);
            }
        });

        return MenuUtils.getMenuResponses(menus);
    }

    private static boolean isActionBased(List<PermissionActionResponse> actions) {
        if (actions == null || actions.isEmpty()) {
            return false;
        }
        return actions.stream().anyMatch(action -> !ACTION_ALL.equals(action.getActionCode()));
    }

    private Set<Long> findActiveIdsWithParentModuleIds(Set<Long> moduleIds) {
        if (moduleIds.isEmpty()) {
            return moduleIds;
        }

        return new LinkedHashSet<>(resourceMapper.findModuleIdsWithParents(moduleIds.stream().toList()));
    }

    private void syncPermission(Long roleId, Set<Long> requestedActiveIds, Set<Long> requestedDeletedIds,
                                Map<Long, Set<String>> moduleActionMap,
                                Map<Long, Set<String>> moduleActionDeletedMap) {
        // INSERT
        requestedActiveIds.forEach(moduleId -> {
            List<Permission> modulePermissions = permissionMapper.findPermissionsByModuleId(moduleId);
            boolean actionBased = modulePermissions.stream()
                    .anyMatch(p -> ACTION_ALL.equals(p.getActionCode()));

            if (actionBased) {
                // Legacy module: a single "ALL" permission controls all actions of the module
                Permission permission = findPermission(moduleId, ACTION_ALL);
                insertRolePermission(roleId, permission);
                return;
            }

            // Action-based module
            // "View details" VIEW is granted by default when the module is enabled.
            Set<String> grantedActions = new LinkedHashSet<>(Set.of(DEFAULT_ACTION_ACCESS));
            Set<String> requestActiveActions = moduleActionMap.get(moduleId);
            Set<String> requestDeletedActions = moduleActionDeletedMap.get(moduleId);

            if (requestActiveActions != null) {
                grantedActions.addAll(requestActiveActions);
            }

            modulePermissions.forEach(p -> {
                boolean isDeleted = !CollectionUtils.isEmpty(requestDeletedActions) && requestDeletedActions.contains(p.getActionCode());
                if (isDeleted) {
                    rolePermissionMapper.deleteByModuleIdAndActionCode(moduleId, p.getActionCode(), roleId);
                } else if (grantedActions.contains(p.getActionCode())) {
                    insertRolePermission(roleId, p);
                }
            });
        });

        // DELETE
        requestedDeletedIds.forEach(moduleId -> rolePermissionMapper.deleteByModuleIdAndRoleId(moduleId, roleId));
    }

    private Permission findPermission(Long moduleId, String actionCode) {
        Map<String, Object> condition = new HashMap<>();
        condition.put("moduleId", moduleId);
        condition.put("actionCode", actionCode);

        Permission permission = permissionMapper.findPermissionByCondition(condition);
        if (permission == null) {
            throw new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
        }
        return permission;
    }

    private void insertRolePermission(Long roleId, Permission permission) {
        RolePermission rolePermission = new RolePermission();
        rolePermission.setRoleId(roleId);
        rolePermission.setPermissionId(permission.getId());
        rolePermissionMapper.insert(rolePermission);
    }

    private Map<Long, Set<String>> buildModuleActionMap(List<PermissionModuleItem> moduleItems, String status) {
        return moduleItems.stream()
                .filter(item -> item.getActions() != null)
                .collect(Collectors.toMap(
                        PermissionModuleItem::getId,
                        item -> item.getActions().stream()
                                .filter(action -> status.equals(action.getRelationStatus()))
                                .map(PermissionActionItem::getActionCode)
                                .filter(Objects::nonNull)
                                .collect(Collectors.toCollection(LinkedHashSet::new)),
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
}
