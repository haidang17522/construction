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
public class LaborReportResponse {
    private Long totalStaff;
    private Long totalAttendanceRecords;
    private Long presentCount;
    private Long absentCount;
    private Long lateCount;
    private Long leaveCount;
    private BigDecimal attendanceRate;
    private List<LaborSummary> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LaborSummary {
        private String staffCode;
        private String staffName;
        private Long presentDays;
        private Long absentDays;
        private Long lateDays;
        private Long leaveDays;
    }
}
