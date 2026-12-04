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
public class QualityResponse {
    private String idHashed;
    private String constructionIdHashed;
    private String constructionCode;
    private String constructionName;
    private LocalDate inspectionDate;
    private String inspectorName;
    private String result;
    private String notes;
    private String status;
}
