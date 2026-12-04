package com.construction.dto.request.construction;

import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.SizeField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau tao moi vat tu")
public class CreateMaterialRequest {

    @NotBlankField(fieldName = "material.code")
    @SizeField(max = 50, fieldName = "material.code")
    @Schema(description = "Ma vat tu")
    private String code;

    @NotBlankField(fieldName = "material.name")
    @SizeField(max = 200, fieldName = "material.name")
    @Schema(description = "Ten vat tu")
    private String name;

    @SizeField(max = 20, fieldName = "material.unit")
    @Schema(description = "Don vi tinh")
    private String unit;

    @Schema(description = "So luong")
    private BigDecimal quantity;

    @Schema(description = "Don gia")
    private BigDecimal unitPrice;

    @Schema(description = "Id hinh anh da upload (hashid), tuy chon")
    private String imageId;
}
