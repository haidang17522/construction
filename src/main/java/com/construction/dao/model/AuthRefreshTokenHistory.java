package com.construction.dao.model;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRefreshTokenHistory implements Serializable {
    private String tokenJti;
    private Long userId;
    private Boolean isRevoke;
    private Boolean isUse;
    private String replacedBy;
    private String deviceId;
    private String userAgent;
    private String ipAddress;
    private LocalDateTime accessExpireAt;
    private LocalDateTime refreshExpireAt;
    private LocalDateTime revokeAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
