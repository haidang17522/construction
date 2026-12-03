package com.construction.dao.model;

import lombok.Data;

import java.util.Date;

@Data
public class Combobox {
    private Long id;
    private String tableName;
    private Long seqNo;
    private String code;
    private String name;
    private String nameEn;
    private String nameLa;
    private String status;
    private String createdBy;
    private Date createdDate;
    private String updatedBy;
    private Date updatedDate;
}
