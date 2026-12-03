package com.construction.service.auth.impl;

import com.construction.config.properties.JwtProperties;
import com.construction.dao.mapper.AuthRefreshTokenHistoryMapper;
import com.construction.dao.model.AuthRefreshTokenHistory;
import com.construction.dao.model.RequestContext;
import com.construction.dto.response.auth.TokenPayload;
import com.construction.service.auth.AuthRefreshTokenHistoryService;
import com.construction.utils.DateTimeUtil;
import com.construction.utils.RequestContextUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthRefreshTokenHistoryServiceImpl implements AuthRefreshTokenHistoryService {
    private final AuthRefreshTokenHistoryMapper authRefreshTokenHistoryMapper;
    private final JwtProperties jwtProperties;
    private final HttpServletRequest httpServletRequest;

    @Override
    @Transactional(readOnly = true)
    public AuthRefreshTokenHistory getByTokenJti(String tokenJti) {
        return authRefreshTokenHistoryMapper.getAuthRefreshTokenHistoryByTokenJti(tokenJti);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(TokenPayload tokenPayload, boolean isUse, boolean isRevoke) {
        Timestamp accessTokenExpired = DateTimeUtil.getTimestampPlusMilliSeconds(
            jwtProperties.getExpiration()
        );

        RequestContext requestContext = RequestContextUtil.getRequestContext(httpServletRequest);

        String deviceId = requestContext.getDeviceId();
        String userAgent = requestContext.getUserAgent();
        String ipAddress = requestContext.getClientIp();

        LocalDateTime accessExpired = accessTokenExpired
            .toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime();

        AuthRefreshTokenHistory refreshToken = AuthRefreshTokenHistory.builder()
            .tokenJti(tokenPayload.getJti())
            .userId(tokenPayload.getUserId())
            .isUse(isUse)
            .isRevoke(isRevoke)
            .deviceId(deviceId)
            .userAgent(userAgent)
            .ipAddress(ipAddress)
            .accessExpireAt(accessExpired)
            .refreshExpireAt(tokenPayload.getExpiredAt())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        authRefreshTokenHistoryMapper.insert(refreshToken);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AuthRefreshTokenHistory authRefreshTokenHistory) {
        authRefreshTokenHistoryMapper.update(authRefreshTokenHistory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bulkRevokeByUserId(Long userId) {
        authRefreshTokenHistoryMapper.bulkRevokeByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findActiveTokenJtisByUserId(Long userId) {
        return authRefreshTokenHistoryMapper.findActiveTokenJtisByUserId(userId);
    }

}
