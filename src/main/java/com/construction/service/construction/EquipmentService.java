package com.construction.service.construction;

import com.construction.dao.model.Equipment;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateEquipmentRequest;
import com.construction.dto.request.construction.SearchEquipmentRequest;
import com.construction.dto.request.construction.UpdateEquipmentRequest;
import com.construction.dto.response.EquipmentResponse;

public interface EquipmentService {
    PageResponse<EquipmentResponse, Equipment> findEquipments(SearchEquipmentRequest request);

    EquipmentResponse findById(Long id);

    Long insertEquipment(CreateEquipmentRequest request);

    void updateEquipment(Long id, UpdateEquipmentRequest request);

    void freezeEquipment(Long id);

    void restoreEquipment(Long id);

    void deleteEquipment(Long id);
}
