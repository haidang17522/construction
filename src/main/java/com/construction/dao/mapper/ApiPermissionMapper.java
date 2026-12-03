package com.construction.dao.mapper;

import com.construction.dao.model.ApiInfo;
import com.construction.dao.model.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApiPermissionMapper {

    List<ApiInfo> findGrantedApiSignaturesByRole(@Param("roles") List<String> roles);

    List<String> findActionCodesByRolesAndModuleCode(@Param("roles") List<String> roles,
                                                     @Param("moduleCode") String moduleCode);

    List<User> findAllSystemUser();

    int clearInstanceCodeByInstance(@Param("instanceCode") String instanceCode);

    int assignInstanceCodeByModuleIds(@Param("instanceCode") String instanceCode,
                                      @Param("moduleIds") List<Long> moduleIds);
}
