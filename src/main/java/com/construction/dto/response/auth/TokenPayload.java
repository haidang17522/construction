package com.construction.dto.response.auth;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class TokenPayload {
  private String jti;
  private Long userId;
  private LocalDateTime expiredAt;
}
