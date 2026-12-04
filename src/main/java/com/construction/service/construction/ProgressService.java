package com.construction.service.construction;

import com.construction.dao.model.ConstructionProgress;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateProgressRequest;
import com.construction.dto.request.construction.SearchProgressRequest;
import com.construction.dto.request.construction.UpdateProgressRequest;
import com.construction.dto.response.ProgressResponse;

public interface ProgressService {
    PageResponse<ProgressResponse, ConstructionProgress> findProgresses(SearchProgressRequest request);

    ProgressResponse findById(Long id);

    Long createProgress(Long constructionId, CreateProgressRequest request);

    void updateProgress(Long id, UpdateProgressRequest request);
}
