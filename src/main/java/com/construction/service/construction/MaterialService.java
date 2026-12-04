package com.construction.service.construction;

import com.construction.dao.model.Material;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateMaterialRequest;
import com.construction.dto.request.construction.SearchMaterialRequest;
import com.construction.dto.request.construction.UpdateMaterialRequest;
import com.construction.dto.response.MaterialResponse;

public interface MaterialService {
    PageResponse<MaterialResponse, Material> findMaterials(SearchMaterialRequest request);

    MaterialResponse findById(Long id);

    Long insertMaterial(CreateMaterialRequest request);

    void updateMaterial(Long id, UpdateMaterialRequest request);

    void freezeMaterial(Long id);

    void restoreMaterial(Long id);

    void deleteMaterial(Long id);
}
