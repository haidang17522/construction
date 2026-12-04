package com.construction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffResponse {
    private String idHashed;
    private String code;
    private String fullName;
    private String phone;
    private String email;
    private String department;
    private String position;
    private LocalDate dateOfBirth;
    private String imageIdHashed;
    private String status;
}
