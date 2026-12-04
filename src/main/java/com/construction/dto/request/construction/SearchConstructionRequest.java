package com.construction.dto.request.construction;

import com.construction.dto.request.PageSearchRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yeu cau tim kiem cong trinh")
public class SearchConstructionRequest extends PageSearchRequest {

    @Schema(description = "Tim kiem theo ma, ten")
    private String keyword;

    @Schema(description = "Trang thai")
    private String status;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("keyword", this.keyword);
        map.put("status", this.status);
        return map;
    }
}
