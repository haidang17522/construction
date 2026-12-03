package com.construction.dao.model;

import com.fasterxml.jackson.annotation.JsonFilter;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@JsonFilter("proxySerializeFilter")
public class Resource {
    private Long id;
    private String code;
    private String name;
    private String nameVi;
    private String nameEn;
    private String nameLa;
    private String urlPath;
    private String description;
    private Long parentId;
    private Long createdBy;
    private Date createdDate;
    private Long updatedBy;
    private Date updatedDate;
    private String status;
    private String relationStatus;
    private List<ResourcePermission> permissions;
}
