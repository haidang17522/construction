package com.construction.service.construction;

import com.construction.dao.model.Construction;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateConstructionRequest;
import com.construction.dto.request.construction.SearchConstructionRequest;
import com.construction.dto.request.construction.UpdateConstructionRequest;
import com.construction.dto.response.ConstructionResponse;

public interface ConstructionService {
    PageResponse<ConstructionResponse, Construction> findConstructions(SearchConstructionRequest request);

    ConstructionResponse findById(Long id);

    Long insertConstruction(CreateConstructionRequest request);

    void updateConstruction(Long id, UpdateConstructionRequest request);

    void freezeConstruction(Long id);

    void restoreConstruction(Long id);

    void deleteConstruction(Long id);
}
