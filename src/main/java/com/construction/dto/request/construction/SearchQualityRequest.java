package com.construction.dto.request.construction;

import com.construction.dto.request.PageSearchRequest;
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
@Schema(description = "Yeu cau tim kiem kiem tra chat luong")
public class SearchQualityRequest extends PageSearchRequest {

    @Schema(description = "Ma cong trinh")
    private Long constructionId;

    @Schema(description = "Ket qua (PASS/FAIL/WARNING)")
    private String result;

    @Schema(description = "Trang thai")
    private String status;

    @Schema(description = "Tu ngay")
    private LocalDate fromDate;

    @Schema(description = "Den ngay")
    private LocalDate toDate;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("constructionId", this.constructionId);
        map.put("result", this.result);
        map.put("status", this.status);
        map.put("fromDate", this.fromDate);
        map.put("toDate", this.toDate);
        return map;
    }
}
