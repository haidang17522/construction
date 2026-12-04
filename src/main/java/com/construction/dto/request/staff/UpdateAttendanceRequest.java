package com.construction.dto.request.staff;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau cap nhat cham cong")
public class UpdateAttendanceRequest {

    @Schema(description = "Gio vao")
    private LocalTime checkIn;

    @Schema(description = "Gio ra")
    private LocalTime checkOut;

    @Schema(description = "Trang thai (PRESENT/ABSENT/LATE/LEAVE)")
    private String status;

    @Schema(description = "Ghi chu")
    private String note;
}
