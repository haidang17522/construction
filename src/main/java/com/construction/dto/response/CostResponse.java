package com.construction.dto.response;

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
public class CostResponse {
    private String idHashed;
    private String constructionIdHashed;
    private String constructionCode;
    private String constructionName;
    private LocalDate costDate;
    private String costType;
    private BigDecimal amount;
    private String description;
    private String status;
}
