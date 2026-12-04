package com.construction.dto.request.construction;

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
@Schema(description = "Yeu cau cap nhat thiet bi")
public class UpdateEquipmentRequest {

    @SizeField(max = 200, fieldName = "equipment.name")
    @Schema(description = "Ten thiet bi")
    private String name;

    @SizeField(max = 100, fieldName = "equipment.equipmentType")
    @Schema(description = "Loai thiet bi")
    private String equipmentType;

    @Schema(description = "So luong")
    private Integer quantity;

    @Schema(description = "Id hinh anh da upload (hashid), tuy chon. Gui null de giu nguyen, gui rong de xoa")
    private String imageId;
}
