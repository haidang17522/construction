package com.construction.dto.request.user;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserProviderRequest {
    private Long providerId;
    private String status;
}
