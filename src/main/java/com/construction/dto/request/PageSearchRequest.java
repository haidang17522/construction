package com.construction.dto.request;

import com.construction.validation.annotation.MinField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Tham so sap xep")
public class PageSearchRequest {
    @Schema(description = "Sap xep (format: field,asc|desc)")
    private String sort;

    @Schema(description = "So trang", example = "1")
    @MinField(value = 1, fieldName = "pageNum")
    private Integer pageNum;

    @Schema(description = "Kich thuoc trang", example = "1")
    @MinField(value = 1, fieldName = "pageSize")
    private Integer pageSize;

    @Schema(description = "Id item can focus sau update, BE tu tinh page dung (hash/raw)")
    private String focusId;
}
