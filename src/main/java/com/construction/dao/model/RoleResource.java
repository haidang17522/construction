package com.construction.dao.model;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class RoleResource {
    private String status;
    private Long id;
    private String code;
    private String name;
    private String nameEn;
    private String nameLa;
    private String urlPath;
    private String description;
    private Long parentId;
    private Long createdBy;
    private Date createdDate;
    private Long updatedBy;
    private Date updatedDate;
    private List<RoleResource> children;
    private String icon;
    private int sortOrder;
}
