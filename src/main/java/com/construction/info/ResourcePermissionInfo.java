package com.construction.info;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResourcePermissionInfo {
    private String permissionKey;
    private Long resourceId;
    private String resourceCode;
}
