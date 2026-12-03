package com.construction.dto.request;

import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.SizeField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thong tin tham so he thong")
public class SystemParamUpdateRequest {
    @Schema(description = "Gia tri tham so he thong")
    private String value;

    @NotBlankField(fieldName = "master.data.name")
    @SizeField(max = 255, fieldName = "master.data.name")
    @Schema(description = "Ten tham so he thong")
    private String name;

    @SizeField(max = 255, fieldName = "master.data.nameEn")
    @Schema(description = "Ten tieng anh tham so he thong")
    private String nameEn;

    @SizeField(max = 250, fieldName = "master.data.description")
    @Schema(description = "Mo ta ")
    private String description;

    @NotBlankField(fieldName = "status")
    @Schema(description = "Trang thai")
    private String status;

    @Schema(description = "thong tin cac option cua combobox")
    private List<SystemParamdetailUpdateRequest> systemParamDetails;
}
