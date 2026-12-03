package com.construction.dao.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemParamDetail {
    private String key;
    private String parentKey;
    private String value;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private String status;
    private String type;
    private String name;
    private String nameEn;
    private Integer seqNo;
}
