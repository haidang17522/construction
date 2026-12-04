package com.construction.dto.request.image;

import com.construction.validation.annotation.NotBlankField;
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
@Schema(description = "Yeu cau tao nhom hinh anh")
public class CreateImageGroupRequest {

    @NotBlankField(fieldName = "imageGroup.code")
    @SizeField(max = 50, fieldName = "imageGroup.code")
    @Schema(description = "Ma nhom hinh anh")
    private String code;

    @NotBlankField(fieldName = "imageGroup.name")
    @SizeField(max = 200, fieldName = "imageGroup.name")
    @Schema(description = "Ten nhom hinh anh")
    private String name;

    @SizeField(max = 500, fieldName = "imageGroup.description")
    @Schema(description = "Mo ta")
    private String description;
}
