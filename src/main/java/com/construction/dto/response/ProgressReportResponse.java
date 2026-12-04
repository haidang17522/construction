package com.construction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressReportResponse {
    private Long totalConstructions;
    private Long inProgressCount;
    private Long completedCount;
    private BigDecimal averageProgressPercent;
    private List<ConstructionProgressSummary> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConstructionProgressSummary {
        private String constructionCode;
        private String constructionName;
        private BigDecimal progressPercent;
        private String status;
    }
}
