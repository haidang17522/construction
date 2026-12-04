package com.construction.dao.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Equipment implements Serializable {
    private Long id;
    private String code;
    private String name;
    private String equipmentType;
    private Integer quantity;
    private Long imageId;
    /** Flag tuy chon: xoa IMAGE_ID khi update (khong luu DB) */
    private Boolean clearImage;
    private String status;
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;
}
