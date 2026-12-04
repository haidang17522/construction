package com.construction.dto.request.construction;

import com.construction.validation.annotation.NotBlankField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau tao moi kiem tra chat luong")
public class CreateQualityRequest {

    @Schema(description = "Ngay kiem tra")
    private LocalDate inspectionDate;

    @Schema(description = "Ten kiem tra vien")
    private String inspectorName;

    @NotBlankField(fieldName = "quality.result")
    @Schema(description = "Ket qua (PASS/FAIL/WARNING)")
    private String result;

    @Schema(description = "Ghi chu")
    private String notes;
}
