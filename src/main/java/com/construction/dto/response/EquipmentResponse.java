package com.construction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentResponse {
    private String idHashed;
    private String code;
    private String name;
    private String equipmentType;
    private Integer quantity;
    private String imageIdHashed;
    private String status;
}
