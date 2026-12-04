package com.construction.dto.request.staff;

import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.SizeField;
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
@Schema(description = "Yeu cau tao moi nhan su")
public class CreateStaffRequest {

    @NotBlankField(fieldName = "staff.code")
    @SizeField(max = 50, fieldName = "staff.code")
    @Schema(description = "Ma nhan su")
    private String code;

    @NotBlankField(fieldName = "staff.fullName")
    @SizeField(max = 150, fieldName = "staff.fullName")
    @Schema(description = "Ho ten")
    private String fullName;

    @SizeField(max = 20, fieldName = "staff.phone")
    @Schema(description = "So dien thoai")
    private String phone;

    @SizeField(max = 150, fieldName = "staff.email")
    @Schema(description = "Email")
    private String email;

    @SizeField(max = 100, fieldName = "staff.department")
    @Schema(description = "Bo phan")
    private String department;

    @SizeField(max = 100, fieldName = "staff.position")
    @Schema(description = "Chuc vu")
    private String position;

    @Schema(description = "Ngay sinh")
    private LocalDate dateOfBirth;

    @Schema(description = "Id hinh anh da upload (hashid), tuy chon")
    private String imageId;
}
