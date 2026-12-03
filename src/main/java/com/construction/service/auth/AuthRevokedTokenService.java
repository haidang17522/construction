package com.construction.service.auth;

import com.construction.dao.model.AuthRevokedToken;
import com.construction.dto.response.auth.TokenPayload;

public interface AuthRevokedTokenService {
    AuthRevokedToken findByTokenJti(String tokenJti);
    void insert(TokenPayload tokenPayload);
    void bulkRevokeFromHistory(Long userId);
}
