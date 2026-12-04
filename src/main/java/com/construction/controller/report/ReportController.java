package com.construction.controller.report;

import com.construction.dto.common.ApiResponse;
import com.construction.dto.request.report.SearchReportRequest;
import com.construction.dto.response.CostReportResponse;
import com.construction.dto.response.EquipmentReportResponse;
import com.construction.dto.response.LaborReportResponse;
import com.construction.dto.response.ProgressReportResponse;
import com.construction.dto.response.QualityReportResponse;
import com.construction.service.report.ReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Report", description = "Bao cao thong ke")
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/progress")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> doGetProgressReport(
            SearchReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getProgressReport(request)));
    }

    @GetMapping("/cost")
    public ResponseEntity<ApiResponse<CostReportResponse>> doGetCostReport(
            SearchReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getCostReport(request)));
    }

    @GetMapping("/equipment")
    public ResponseEntity<ApiResponse<EquipmentReportResponse>> doGetEquipmentReport(
            SearchReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getEquipmentReport(request)));
    }

    @GetMapping("/labor")
    public ResponseEntity<ApiResponse<LaborReportResponse>> doGetLaborReport(
            SearchReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getLaborReport(request)));
    }

    @GetMapping("/quality")
    public ResponseEntity<ApiResponse<QualityReportResponse>> doGetQualityReport(
            SearchReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getQualityReport(request)));
    }
}
