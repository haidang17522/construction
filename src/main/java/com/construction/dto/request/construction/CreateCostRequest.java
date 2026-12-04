package com.construction.dto.request.construction;

import com.construction.validation.annotation.NotBlankField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau tao moi chi phi")
public class CreateCostRequest {

    @Schema(description = "Ngay chi phi")
    private LocalDate costDate;

    @NotBlankField(fieldName = "cost.costType")
    @Schema(description = "Loai chi phi (MATERIAL/LABOR/EQUIPMENT/OTHER)")
    private String costType;

    @Schema(description = "So tien")
    private BigDecimal amount;

    @Schema(description = "Mo ta")
    private String description;
}
