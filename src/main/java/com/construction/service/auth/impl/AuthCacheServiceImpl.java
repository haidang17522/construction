package com.construction.service.auth.impl;

import com.construction.config.properties.JwtProperties;
import com.construction.constant.ErrorCode;
import com.construction.dao.mapper.UserMapper;
import com.construction.dao.model.AuthRevokedToken;
import com.construction.dao.model.User;
import com.construction.dto.response.auth.TokenCacheData;
import com.construction.exception.BusinessException;
import com.construction.service.auth.AuthCacheService;
import com.construction.service.auth.AuthRevokedTokenService;
import com.construction.utils.DateTimeUtil;
import com.construction.utils.TraceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthCacheServiceImpl implements AuthCacheService {
  private final RedisTemplate<String, Object> stringRedisTemplate;
  private final JwtProperties jwtProperties;
  private final AuthRevokedTokenService tokenService;
  private final UserMapper userMapper;

  private static final String USER_TOKEN_KEY   = "auth:user:";
  private static final String TOKEN_DATA_KEY = "auth:token:";
  private static final String TOKEN_BLACKLIST_KEY = "token:blacklist:";

  @Override
  public TokenCacheData getTokenData(Long userId) {
    try {
      String key = USER_TOKEN_KEY + userId;

      Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);

      if (entries.isEmpty()) {
        log.warn("[{}]>>> Cache miss for userId fallbackFromDb: {}", TraceUtil.getRequestId(), userId);
        fallbackFromDb(userId);
      }

      return TokenCacheData.builder()
          .userId(Long.valueOf(String.valueOf(entries.get("userId"))))
          .username(String.valueOf(entries.get("username")))
          .tokenVersion(Long.valueOf(String.valueOf(entries.get("tokenVersion"))))
          .loginTime(Long.valueOf(String.valueOf(entries.get("loginTime"))))
          .build();
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.getTokenData()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
        return fallbackFromDb(userId);
    }
  }

  private TokenCacheData fallbackFromDb(Long userId) {
    User u = Optional.ofNullable(userMapper.findById(userId)).orElseThrow(() -> {
        log.error("[{}]>>> AuthCacheServiceImpl.fallbackFromDb() User not found, userId: {}", TraceUtil.getRequestId(), userId);
        return new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
      });
    return TokenCacheData.builder()
            .userId(userId)
            .username(u.getUsername())
            .tokenVersion(u.getTokenVersion())
            .build();
  }

  @Override
  public Long getTokenVersion(Long userId) {
    TokenCacheData cacheData = getTokenData(userId);
    return cacheData.getTokenVersion();
  }

  @Override
  public void cacheUserData(User user) {
    try {
      create(user);
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.cacheUserData()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
    }
  }

  @Override
  public void updateTokenVersion(Long userId, Long tokenVersion) {
    try {
      String key = USER_TOKEN_KEY + userId;

      Boolean hasKey = stringRedisTemplate.hasKey(key);
      if (!hasKey) {
        log.warn("Cache not found for userId={}, cannot update tokenVersion", userId);
        return;
      }

      stringRedisTemplate.opsForHash().put(
          key,
          "tokenVersion",
          String.valueOf(tokenVersion)
      );
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.updateTokenVersion()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
    }
  }

  @Override
  public void addBlackListToken(String tokenId) {
    try {
      Timestamp accessTokenExpired = DateTimeUtil.getTimestampPlusMilliSeconds(
          jwtProperties.getExpiration()
      );

      String key = TOKEN_BLACKLIST_KEY + tokenId;
      stringRedisTemplate.opsForValue().set(key, StringUtils.EMPTY);
      stringRedisTemplate.expireAt(key, accessTokenExpired);
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.addBlackListToken()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
    }
  }


  @Override
  public boolean isTokenBlacklisted(String tokenId) {
    try {
      return stringRedisTemplate.hasKey(TOKEN_BLACKLIST_KEY + tokenId);
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.isTokenBlacklisted()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
      AuthRevokedToken revokedToken  = tokenService.findByTokenJti(tokenId);
      return revokedToken  != null;
    }
  }

  @Override
  public void deleteUserData(String userId) {
    try {
      String userTokenKey = USER_TOKEN_KEY + userId;
      String tokenId      = String.valueOf(stringRedisTemplate.opsForValue().get(userTokenKey));

      if (tokenId != null) {
        stringRedisTemplate.delete(TOKEN_DATA_KEY + tokenId);
      }
      stringRedisTemplate.delete(userTokenKey);
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.deleteUserData()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
    }
  }

  @Override
  public void addCache(String key, Map<String, Object> data, Long ttl) {
    try {
      stringRedisTemplate.opsForHash().putAll(key, data);
      stringRedisTemplate.expire(key, Duration.ofSeconds(ttl));
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.addCache()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
    }
  }

  @Override
  public void delete(String key) {
    try {
      stringRedisTemplate.delete(key);
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.delete() key={} ERROR: {}", TraceUtil.getRequestId(), key, e.getMessage(), e);
    }
  }

  @Override
  public Map<Object, Object> getCache(String key) {
    try {
      return stringRedisTemplate.opsForHash().entries(key);
    } catch (Exception e){
      log.error("[{}]>>>  AuthCacheServiceImpl.getCache()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
      return Map.of();
    }
  }

  @Override
  public String getCache(String key, String field) {
    try {
      if (!stringRedisTemplate.opsForHash().hasKey(key, field)) {
        return null;
      }
      Object value = stringRedisTemplate.opsForHash().get(key, field);
      if (value instanceof String) {
        return (String) value;
      }
      throw new IllegalArgumentException("Field " + field + " in key " + key + " is not a String");
    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.getCache()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
      return null;
    }
  }


  private void create(User user) {
    try {
      Duration ttl = getTtl();
      String userTokenKey = USER_TOKEN_KEY + user.getId();

      Map<String, String> values = Map.of(
          "userId", user.getId().toString(),
          "username", user.getUsername(),
          "tokenVersion", String.valueOf(user.getTokenVersion()),
          "loginTime", String.valueOf(System.currentTimeMillis())
      );

      stringRedisTemplate.opsForHash().putAll(userTokenKey, values);
      stringRedisTemplate.expire(userTokenKey, ttl);

    } catch (Exception e) {
      log.error("[{}]>>>  AuthCacheServiceImpl.create()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
    }
  }

  private Duration getTtl() {
    return Duration.ofMillis(jwtProperties.getExpiration());
  }

}
