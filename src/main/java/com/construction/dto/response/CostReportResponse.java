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
public class CostReportResponse {
    private BigDecimal totalAmount;
    private Long totalEntries;
    private List<CostByTypeSummary> byType;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CostByTypeSummary {
        private String costType;
        private BigDecimal totalAmount;
        private Long entryCount;
    }
}
