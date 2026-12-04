package com.construction.service.report.impl;

import com.construction.constant.ErrorCode;
import com.construction.dao.mapper.ReportMapper;
import com.construction.dto.request.report.SearchReportRequest;
import com.construction.dto.response.CostReportResponse;
import com.construction.dto.response.EquipmentReportResponse;
import com.construction.dto.response.LaborReportResponse;
import com.construction.dto.response.ProgressReportResponse;
import com.construction.dto.response.QualityReportResponse;
import com.construction.exception.BusinessException;
import com.construction.service.report.ReportService;
import com.construction.utils.TraceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    private final ReportMapper reportMapper;

    @Override
    public ProgressReportResponse getProgressReport(SearchReportRequest request) {
        try {
            Map<String, Object> summary = reportMapper.selectProgressSummary(request.toMap());
            List<Map<String, Object>> items = reportMapper.selectProgressItems(request.toMap());

            ProgressReportResponse response = new ProgressReportResponse();
            response.setTotalConstructions(toLong(summary.get("totalConstructions")));
            response.setInProgressCount(toLong(summary.get("inProgressCount")));
            response.setCompletedCount(toLong(summary.get("completedCount")));
            response.setAverageProgressPercent(toBigDecimal(summary.get("averageProgressPercent")));
            response.setItems(items == null ? List.of() : items.stream().map(item ->
                    new ProgressReportResponse.ConstructionProgressSummary(
                            (String) item.get("constructionCode"),
                            (String) item.get("constructionName"),
                            toBigDecimal(item.get("progressPercent")),
                            (String) item.get("status")
                    )).toList());
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ReportServiceImpl.getProgressReport() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }

    @Override
    public CostReportResponse getCostReport(SearchReportRequest request) {
        try {
            Map<String, Object> summary = reportMapper.selectCostSummary(request.toMap());
            List<Map<String, Object>> byType = reportMapper.selectCostByType(request.toMap());

            CostReportResponse response = new CostReportResponse();
            response.setTotalAmount(toBigDecimal(summary.get("totalAmount")));
            response.setTotalEntries(toLong(summary.get("totalEntries")));
            response.setByType(byType == null ? List.of() : byType.stream().map(item ->
                    new CostReportResponse.CostByTypeSummary(
                            (String) item.get("costType"),
                            toBigDecimal(item.get("totalAmount")),
                            toLong(item.get("entryCount"))
                    )).toList());
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ReportServiceImpl.getCostReport() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }

    @Override
    public EquipmentReportResponse getEquipmentReport(SearchReportRequest request) {
        try {
            Map<String, Object> summary = reportMapper.selectEquipmentSummary(request.toMap());
            List<Map<String, Object>> items = reportMapper.selectEquipmentItems(request.toMap());

            EquipmentReportResponse response = new EquipmentReportResponse();
            response.setTotalEquipments(toLong(summary.get("totalEquipments")));
            response.setTotalQuantity(toLong(summary.get("totalQuantity")));
            response.setItems(items == null ? List.of() : items.stream().map(item ->
                    new EquipmentReportResponse.EquipmentSummary(
                            (String) item.get("code"),
                            (String) item.get("name"),
                            (String) item.get("equipmentType"),
                            toInt(item.get("quantity")),
                            (String) item.get("status")
                    )).toList());
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ReportServiceImpl.getEquipmentReport() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }

    @Override
    public LaborReportResponse getLaborReport(SearchReportRequest request) {
        try {
            Map<String, Object> summary = reportMapper.selectLaborSummary(request.toMap());
            List<Map<String, Object>> items = reportMapper.selectLaborItems(request.toMap());

            LaborReportResponse response = new LaborReportResponse();
            response.setTotalStaff(toLong(summary.get("totalStaff")));
            response.setTotalAttendanceRecords(toLong(summary.get("totalAttendanceRecords")));
            response.setPresentCount(toLong(summary.get("presentCount")));
            response.setAbsentCount(toLong(summary.get("absentCount")));
            response.setLateCount(toLong(summary.get("lateCount")));
            response.setLeaveCount(toLong(summary.get("leaveCount")));
            response.setAttendanceRate(toBigDecimal(summary.get("attendanceRate")));
            response.setItems(items == null ? List.of() : items.stream().map(item ->
                    new LaborReportResponse.LaborSummary(
                            (String) item.get("staffCode"),
                            (String) item.get("staffName"),
                            toLong(item.get("presentDays")),
                            toLong(item.get("absentDays")),
                            toLong(item.get("lateDays")),
                            toLong(item.get("leaveDays"))
                    )).toList());
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ReportServiceImpl.getLaborReport() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }

    @Override
    public QualityReportResponse getQualityReport(SearchReportRequest request) {
        try {
            Map<String, Object> summary = reportMapper.selectQualitySummary(request.toMap());
            List<Map<String, Object>> items = reportMapper.selectQualityItems(request.toMap());

            QualityReportResponse response = new QualityReportResponse();
            response.setTotalInspections(toLong(summary.get("totalInspections")));
            response.setPassCount(toLong(summary.get("passCount")));
            response.setFailCount(toLong(summary.get("failCount")));
            response.setWarningCount(toLong(summary.get("warningCount")));
            response.setPassRate(toBigDecimal(summary.get("passRate")).doubleValue());
            response.setItems(items == null ? List.of() : items.stream().map(item ->
                    new QualityReportResponse.QualitySummary(
                            (String) item.get("constructionCode"),
                            (String) item.get("constructionName"),
                            toLong(item.get("passCount")),
                            toLong(item.get("failCount")),
                            toLong(item.get("warningCount"))
                    )).toList());
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ReportServiceImpl.getQualityReport() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }

    private Long toLong(Object value) {
        if (value == null) return 0L;
        if (value instanceof Number number) return number.longValue();
        return Long.parseLong(value.toString());
    }

    private Integer toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Number number) return number.intValue();
        return Integer.parseInt(value.toString());
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal decimal) return decimal;
        if (value instanceof Number number) {
            return new BigDecimal(number.toString()).setScale(2, RoundingMode.HALF_UP);
        }
        return new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP);
    }
}
