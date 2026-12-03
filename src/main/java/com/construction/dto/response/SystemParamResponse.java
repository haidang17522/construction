package com.construction.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thong tin tham so he thong")
public class SystemParamResponse {
    @Schema(description = "Ma tham so he thong")
    private String key;

    @Schema(description = "Gia tri tham so he thong")
    private String value;

    @Schema(description = "Ten tham so he thong")
    private String name;

    @Schema(description = "Ten tieng anh tham so he thong")
    private String nameEn;

    @Schema(description = "Mo ta ")
    private String description;

    @Schema(description = "Thoi gian tao")
    private String createdAt;

    @Schema(description = "Thoi gian chinh sua")
    private String updatedAt;

    @Schema(description = "Nguoi tao")
    private Long createdBy;

    @Schema(description = "Nguoi chinh sua")
    private Long updatedBy;

    @Schema(description = "Trang thai")
    private String status;

    @Schema(description = "Co yeu cau da ngon ngu khong")
    private Boolean requireMultiLang;
}
