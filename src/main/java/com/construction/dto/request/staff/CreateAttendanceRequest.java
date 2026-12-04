package com.construction.dto.request.staff;

import com.construction.validation.annotation.NotBlankField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau tao moi cham cong")
public class CreateAttendanceRequest {

    @Schema(description = "Ngay lam viec")
    private LocalDate workDate;

    @Schema(description = "Gio vao")
    private LocalTime checkIn;

    @Schema(description = "Gio ra")
    private LocalTime checkOut;

    @NotBlankField(fieldName = "attendance.status")
    @Schema(description = "Trang thai (PRESENT/ABSENT/LATE/LEAVE)")
    private String status;

    @Schema(description = "Ghi chu")
    private String note;
}
