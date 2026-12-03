package com.construction.dao.mapper;

import com.construction.dao.model.AuthRefreshTokenHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AuthRefreshTokenHistoryMapper {
    AuthRefreshTokenHistory getAuthRefreshTokenHistoryByTokenJti(@Param("tokenJti") String tokenJti);

    int insert(AuthRefreshTokenHistory authRefreshTokenHistory);

    int update(AuthRefreshTokenHistory authRefreshTokenHistory);

    int deleteAuthRefreshTokenHistoryByTokenJti(@Param("tokenJti") String tokenJti);

    int bulkRevokeByUserId(@Param("userId") Long userId);

    List<String> findActiveTokenJtisByUserId(@Param("userId") Long userId);
}
