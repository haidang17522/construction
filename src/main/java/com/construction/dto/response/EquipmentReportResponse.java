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
public class EquipmentReportResponse {
    private Long totalEquipments;
    private Long totalQuantity;
    private List<EquipmentSummary> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EquipmentSummary {
        private String code;
        private String name;
        private String equipmentType;
        private Integer quantity;
        private String status;
    }
}
