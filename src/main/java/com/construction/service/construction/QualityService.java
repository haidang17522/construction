package com.construction.service.construction;

import com.construction.dao.model.QualityInspection;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateQualityRequest;
import com.construction.dto.request.construction.SearchQualityRequest;
import com.construction.dto.request.construction.UpdateQualityRequest;
import com.construction.dto.response.QualityResponse;

public interface QualityService {
    PageResponse<QualityResponse, QualityInspection> findInspections(SearchQualityRequest request);

    QualityResponse findById(Long id);

    Long createInspection(Long constructionId, CreateQualityRequest request);

    void updateInspection(Long id, UpdateQualityRequest request);
}
