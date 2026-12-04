package com.construction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MaterialResponse {
    private String idHashed;
    private String code;
    private String name;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private String imageIdHashed;
    private String status;
}
