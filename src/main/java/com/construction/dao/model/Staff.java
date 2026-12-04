package com.construction.dao.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Staff implements Serializable {
    private Long id;
    private String code;
    private String fullName;
    private String phone;
    private String email;
    private String department;
    private String position;
    private LocalDate dateOfBirth;
    private Long imageId;
    /** Flag tuy chon: xoa IMAGE_ID khi update (khong luu DB) */
    private Boolean clearImage;
    private String status;
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;
}
