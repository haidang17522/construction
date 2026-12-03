package com.construction.dao.model;

import lombok.Data;

import java.util.Date;

@Data
public class BaseModel {
    private Date createdDate;
    private Long createdBy;
    private Long updatedBy;
    private Date updatedDate;
    private Date approvedDate;
    private Long approvedBy;
}
