package com.construction.dao.mapper;


import com.construction.dao.model.Role;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface RoleMapper {
    List<Role> findByUserId(Long userId);

    List<Role> findDynamicRoles(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicRoles(Map<String, Object> params);

    int updateRoles(Role role);

    int insertRole(Role role);

    Role findByDynamicRole(Map<String, Object> params);
}
