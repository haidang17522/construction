package com.construction.dao.mapper;

import com.construction.dao.model.UserAuthProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserAuthProviderMapper {
    boolean existsByUserAndProvider(@Param("userId") Long userId, @Param("providerId") Long providerId);

    int insert(UserAuthProvider userAuthProvider);

    int update(UserAuthProvider userAuthProvider);

    long countByParams(@Param("params") Map<String, Object> params);

    UserAuthProvider getByUserAndProvider(@Param("userId") Long userId, @Param("providerId") Long providerId);

    List<UserAuthProvider> findByParams(@Param("params") Map<String, Object> params);

    long countNonDeletedByProviderId(@Param("providerId") Long providerId);
}
