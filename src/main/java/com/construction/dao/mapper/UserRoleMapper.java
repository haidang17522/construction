package com.construction.dao.mapper;

import com.construction.dao.model.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserRoleMapper {
    boolean existsByUserAndRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    int insertUserRole(UserRole userRole);

    int updateUserRole(UserRole userRole);

    List<Long> findRoleIdsByUserId(@Param("userId") Long userId, @Param("status") String status);
}
