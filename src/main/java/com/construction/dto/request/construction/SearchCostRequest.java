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
@Schema(description = "Yeu cau tim kiem chi phi")
public class SearchCostRequest extends PageSearchRequest {

    @Schema(description = "Ma cong trinh")
    private Long constructionId;

    @Schema(description = "Loai chi phi (MATERIAL/LABOR/EQUIPMENT/OTHER)")
    private String costType;

    @Schema(description = "Trang thai")
    private String status;

    @Schema(description = "Tu ngay")
    private LocalDate fromDate;

    @Schema(description = "Den ngay")
    private LocalDate toDate;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("constructionId", this.constructionId);
        map.put("costType", this.costType);
        map.put("status", this.status);
        map.put("fromDate", this.fromDate);
        map.put("toDate", this.toDate);
        return map;
    }
}
