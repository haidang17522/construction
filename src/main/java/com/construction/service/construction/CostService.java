package com.construction.service.construction;

import com.construction.dao.model.ConstructionCost;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateCostRequest;
import com.construction.dto.request.construction.SearchCostRequest;
import com.construction.dto.request.construction.UpdateCostRequest;
import com.construction.dto.response.CostResponse;

public interface CostService {
    PageResponse<CostResponse, ConstructionCost> findCosts(SearchCostRequest request);

    CostResponse findById(Long id);

    Long createCost(Long constructionId, CreateCostRequest request);

    void updateCost(Long id, UpdateCostRequest request);
}
