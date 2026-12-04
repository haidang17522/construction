package com.construction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QualityReportResponse {
    private Long totalInspections;
    private Long passCount;
    private Long failCount;
    private Long warningCount;
    private Double passRate;
    private List<QualitySummary> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QualitySummary {
        private String constructionCode;
        private String constructionName;
        private Long passCount;
        private Long failCount;
        private Long warningCount;
    }
}
