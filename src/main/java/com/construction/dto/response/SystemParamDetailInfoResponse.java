package com.construction.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(description = "Thong tin tham so he thong")
public class SystemParamDetailInfoResponse {
    @Schema(description = "Ma tham so he thong")
    private String key;
    @Schema(description = "Ma tham so cha")
    private String parentKey;
    @Schema(description = "Gia tri tham so he thong")
    private String value;
    @Schema(description = "Ten theo ngon ngu")
    private String systemName;
    @Schema(description = "Thoi gian tao")
    private LocalDateTime createdAt;
    @Schema(description = "Nguoi tao")
    private String createdBy;
    @Schema(description = "Nguoi chinh sua")
    private String updatedBy;
    @Schema(description = "Thoi gian chinh sua")
    private LocalDateTime updatedAt;
    @Schema(description = "Trang thai")
    private String status;
    @Schema(description = "Loai")
    private String type;
    @Schema(description = "Ten")
    private String name;
    @Schema(description = "Ten trong tieng anh")
    private String nameEn;
    @Schema(description = "So thu tu")
    private Integer seqNo;
}
