package com.construction.dto.response.auth;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenCacheData {
  private Long userId;
  private String username;
  private Long tokenVersion;
  private Long loginTime;
}
