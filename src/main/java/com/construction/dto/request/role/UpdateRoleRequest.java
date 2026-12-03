package com.construction.dto.request.role;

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
@Schema(description = "Yeu cau cap nhat vai tro")
public class UpdateRoleRequest {
    @SizeField(max = 150, fieldName = "name")
    @Schema(description = "Ten")
    private String name;

    @SizeField(max = 200, fieldName = "description")
    @Schema(description = "Mo ta")
    private String description;
}
