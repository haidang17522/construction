package com.construction.dto.request.construction;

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
@Schema(description = "Yeu cau tao moi thiet bi")
public class CreateEquipmentRequest {

    @NotBlankField(fieldName = "equipment.code")
    @SizeField(max = 50, fieldName = "equipment.code")
    @Schema(description = "Ma thiet bi")
    private String code;

    @NotBlankField(fieldName = "equipment.name")
    @SizeField(max = 200, fieldName = "equipment.name")
    @Schema(description = "Ten thiet bi")
    private String name;

    @SizeField(max = 100, fieldName = "equipment.equipmentType")
    @Schema(description = "Loai thiet bi")
    private String equipmentType;

    @Schema(description = "So luong")
    private Integer quantity;

    @Schema(description = "Id hinh anh da upload (hashid), tuy chon")
    private String imageId;
}
