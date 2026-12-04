package com.construction.service.report;

import com.construction.dto.request.report.SearchReportRequest;
import com.construction.dto.response.CostReportResponse;
import com.construction.dto.response.EquipmentReportResponse;
import com.construction.dto.response.LaborReportResponse;
import com.construction.dto.response.ProgressReportResponse;
import com.construction.dto.response.QualityReportResponse;

public interface ReportService {
    ProgressReportResponse getProgressReport(SearchReportRequest request);

    CostReportResponse getCostReport(SearchReportRequest request);

    EquipmentReportResponse getEquipmentReport(SearchReportRequest request);

    LaborReportResponse getLaborReport(SearchReportRequest request);

    QualityReportResponse getQualityReport(SearchReportRequest request);
}
