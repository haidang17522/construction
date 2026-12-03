package com.construction.service.auth;

import com.construction.dao.model.AuthRefreshTokenHistory;
import com.construction.dto.response.auth.TokenPayload;

import java.util.List;

public interface AuthRefreshTokenHistoryService {
    AuthRefreshTokenHistory getByTokenJti(String tokenJti);

    void insert(TokenPayload tokenPayload, boolean isUse, boolean isRevoke);

    void update(AuthRefreshTokenHistory authRefreshTokenHistory);

    void bulkRevokeByUserId(Long userId);

    List<String> findActiveTokenJtisByUserId(Long userId);
}
