package com.construction.dto.request.construction;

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
@Schema(description = "Yeu cau cap nhat chi phi")
public class UpdateCostRequest {

    @Schema(description = "Ngay chi phi")
    private LocalDate costDate;

    @Schema(description = "Loai chi phi")
    private String costType;

    @Schema(description = "So tien")
    private BigDecimal amount;

    @Schema(description = "Mo ta")
    private String description;
}
