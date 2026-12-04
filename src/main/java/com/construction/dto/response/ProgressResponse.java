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
public class ProgressResponse {
    private String idHashed;
    private String constructionIdHashed;
    private String constructionCode;
    private String constructionName;
    private LocalDate progressDate;
    private BigDecimal percentComplete;
    private String description;
    private String status;
}
