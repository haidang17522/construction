package com.construction.dao.model;

import lombok.Data;

import java.util.Date;

/**
 * Role entity mapped to ROLE table
 */
@Data
public class Branch {
    private Long id;
    private String code;
    private String name;
    private String shortName;
    private String address;
    private Date lastUpdated;
    private String status;
    private Date createdDate;
    private Long createdBy;
    private Long updatedBy;
    private Date updatedDate;
}
