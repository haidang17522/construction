package com.construction.dto.request.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau bao cao (khoang thoi gian)")
public class SearchReportRequest {

    @Schema(description = "Tu ngay")
    private LocalDate fromDate;

    @Schema(description = "Den ngay")
    private LocalDate toDate;

    @Schema(description = "Ma cong trinh (neu co)")
    private Long constructionId;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("fromDate", this.fromDate);
        map.put("toDate", this.toDate);
        map.put("constructionId", this.constructionId);
        return map;
    }
}
