package com.construction.service.auth.impl;

import com.construction.constant.ErrorCode;
import com.construction.dao.mapper.AuthRevokedTokenMapper;
import com.construction.dao.model.AuthRevokedToken;
import com.construction.dto.response.auth.TokenPayload;
import com.construction.exception.BusinessException;
import com.construction.service.auth.AuthRevokedTokenService;
import com.construction.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthRevokedTokenServiceImpl implements AuthRevokedTokenService {
    private final AuthRevokedTokenMapper authRevokedTokenMapper;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional(readOnly = true)
    public AuthRevokedToken findByTokenJti(String tokenJti) {
        return authRevokedTokenMapper.getAuthRevokedTokenByTokenJti(tokenJti);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(TokenPayload tokenPayload) {
        AuthRevokedToken revokedToken = AuthRevokedToken.builder()
                .tokenJti(tokenPayload.getJti())
                .userId(tokenPayload.getUserId())
                .expiredAt(tokenPayload.getExpiredAt())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        try {
            authRevokedTokenMapper.insertAuthRevokedToken(revokedToken);
        } catch (DuplicateKeyException e) {
            log.error(">> Token with jti {} has already been revoked", tokenPayload.getJti());
            throw new BusinessException(ErrorCode.ATH_TOKEN_INVALID);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bulkRevokeFromHistory(Long userId) {
        authRevokedTokenMapper.bulkRevokeFromHistory(userId);
    }

}
