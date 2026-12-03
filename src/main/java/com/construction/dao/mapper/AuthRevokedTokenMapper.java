package com.construction.dao.mapper;

import com.construction.dao.model.AuthRevokedToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthRevokedTokenMapper {
    AuthRevokedToken getAuthRevokedTokenByTokenJti(@Param("tokenJti") String tokenJti);

    int insertAuthRevokedToken(AuthRevokedToken authRevokedToken);

    int updateAuthRevokedToken(AuthRevokedToken authRevokedToken);

    int bulkRevokeFromHistory(@Param("userId") Long userId);
}
