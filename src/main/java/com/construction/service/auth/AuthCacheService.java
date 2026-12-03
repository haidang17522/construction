package com.construction.service.auth;

import com.construction.dao.model.User;
import com.construction.dto.response.auth.TokenCacheData;

import java.util.Map;

public interface AuthCacheService {
    TokenCacheData getTokenData(Long userId);

    Long getTokenVersion(Long userId);

    void cacheUserData(User user);

    void updateTokenVersion(Long userId, Long tokenVersion);

    void addBlackListToken(String tokenId);

    boolean isTokenBlacklisted(String tokenId);

    void deleteUserData(String userId);

    void addCache(String key, Map<String, Object> data, Long ttl);

    void delete(String key);

    Map<Object, Object> getCache(String key);

    String getCache(String key, String field);
}
