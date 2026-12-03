package com.construction.dao.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemParam {
    private Long id;
    private String key;
    private String value;
    private String description;
    private LocalDateTime createdDate;
    private String name;
    private String nameEn;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime updatedTime;
    private String type;
}
