package com.construction.dto.request;

import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.SizeField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(description = "Yeu cau tao moi chi tiet tham so he thong")
public class SystemParamDetailCreateRequest {
    @NotBlankField(fieldName = "master.data.key")
    @SizeField(max = 50, fieldName = "master.data.key")
    @Schema(description = "Ma chi tiet tham so he thong")
    private String key;

    @NotBlankField(fieldName = "master.data.value")
    @Schema(description = "Gia tri chi tiet tham so he thong")
    private String value;

    @NotBlankField(fieldName = "master.data.name")
    @SizeField(max = 150, fieldName = "master.data.name")
    @Schema(description = "Ten")
    private String name;

    @SizeField(max = 150, fieldName = "nameEn")
    @Schema(description = "Ten trong tieng anh")
    private String nameEn;
}
