package com.construction.dto.request.staff;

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
@Schema(description = "Yeu cau tim kiem nhan su")
public class SearchStaffRequest extends PageSearchRequest {

    @Schema(description = "Tim kiem theo ma, ten, so dien thoai")
    private String keyword;

    @Schema(description = "Trang thai")
    private String status;

    @Schema(description = "Bo phan")
    private String department;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("keyword", this.keyword);
        map.put("status", this.status);
        map.put("department", this.department != null ? "%" + this.department + "%" : null);
        return map;
    }
}
