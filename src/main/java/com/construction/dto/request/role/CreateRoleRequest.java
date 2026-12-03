package com.construction.dto.request.role;

import com.construction.constant.SystemParamKeys;
import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.PatternFieldDb;
import com.construction.validation.annotation.SizeField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau tao moi vai tro")
public class CreateRoleRequest {
    @NotBlankField(fieldName = "master.data.code")
    @SizeField(max = 50, fieldName = "master.data.code")
    @PatternFieldDb(sysParamKey = SystemParamKeys.CODE_MDA_PATTERN, fieldName = "master.data.code")
    @Schema(description = "Ma")
    private String code;

    @NotBlankField(fieldName = "master.data.name")
    @SizeField(max = 150, fieldName = "master.data.name")
    @Schema(description = "Ten")
    private String name;

    @SizeField(max = 200, fieldName = "master.data.description")
    @Schema(description = "Mo ta")
    private String description;
}
