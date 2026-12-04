package com.construction.dto.request.staff;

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
@Schema(description = "Yeu cau tim kiem cham cong")
public class SearchAttendanceRequest extends PageSearchRequest {

    @Schema(description = "Ma nhan su")
    private Long staffId;

    @Schema(description = "Trang thai (PRESENT/ABSENT/LATE/LEAVE)")
    private String status;

    @Schema(description = "Tu ngay")
    private LocalDate fromDate;

    @Schema(description = "Den ngay")
    private LocalDate toDate;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("staffId", this.staffId);
        map.put("status", this.status);
        map.put("fromDate", this.fromDate);
        map.put("toDate", this.toDate);
        return map;
    }
}
