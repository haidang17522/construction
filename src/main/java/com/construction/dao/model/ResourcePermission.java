package com.construction.dao.model;

import lombok.Data;

import java.util.Date;

@Data
public class ResourcePermission {
    private Long id;
    private Long resourceId;
    private String permissionKey;
    private String description;
    private Long createdBy;
    private Date createdDate;
    private Long updatedBy;
    private Date updatedDate;
    private String status;
}
