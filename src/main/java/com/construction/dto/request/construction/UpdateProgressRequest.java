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
@Schema(description = "Yeu cau cap nhat tien do")
public class UpdateProgressRequest {

    @Schema(description = "Ngay bao cao")
    private LocalDate progressDate;

    @Schema(description = "Phan tram hoan thanh (0-100)")
    private BigDecimal percentComplete;

    @Schema(description = "Mo ta")
    private String description;

    @Schema(description = "Trang thai")
    private String status;
}
