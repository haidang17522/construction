package com.construction.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class SystemParamdetailUpdateRequest {
    @Schema(description = "Ma tham so he thong")
    private String key;
    @Schema(description = "Gia tri tham so he thong")
    private String value;
    @Schema(description = "Trang thai")
    private String status;
    @Schema(description = "Ten")
    private String name;
    @Schema(description = "Ten trong tieng anh")
    private String nameEn;
}
