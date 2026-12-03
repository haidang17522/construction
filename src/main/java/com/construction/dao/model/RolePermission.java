package com.construction.dao.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolePermission {
    private Long roleId;
    private Long permissionId;
    private LocalDateTime createdAt;
    private Long createdBy;
}
