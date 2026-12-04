package com.construction.dto.request.construction;

import com.construction.validation.annotation.SizeField;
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
@Schema(description = "Yeu cau cap nhat cong trinh")
public class UpdateConstructionRequest {

    @SizeField(max = 200, fieldName = "construction.name")
    @Schema(description = "Ten cong trinh")
    private String name;

    @SizeField(max = 500, fieldName = "construction.address")
    @Schema(description = "Dia chi")
    private String address;

    @Schema(description = "Ngay bat dau")
    private LocalDate startDate;

    @Schema(description = "Ngay ket thuc")
    private LocalDate endDate;

    @Schema(description = "Ngan sach")
    private BigDecimal budget;

    @Schema(description = "Phan tram hoan thanh (0-100)")
    private BigDecimal progressPercent;

    @Schema(description = "Mo ta")
    private String description;

    @Schema(description = "Id hinh anh da upload (hashid), tuy chon. Gui null de giu nguyen, gui rong de xoa")
    private String imageId;
}
