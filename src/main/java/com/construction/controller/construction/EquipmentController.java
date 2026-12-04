package com.construction.controller.construction;

import com.construction.dao.model.Equipment;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateEquipmentRequest;
import com.construction.dto.request.construction.SearchEquipmentRequest;
import com.construction.dto.request.construction.UpdateEquipmentRequest;
import com.construction.dto.response.EquipmentResponse;
import com.construction.service.construction.EquipmentService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/equipments")
@RequiredArgsConstructor
@Tag(name = "Equipment", description = "Quan ly thiet bi")
public class EquipmentController {
    private final EquipmentService equipmentService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> doGetEquipments(SearchEquipmentRequest request) {
        PageResponse<EquipmentResponse, Equipment> response =
                equipmentService.findEquipments(request);
        List<EquipmentResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{idHash}")
    public ResponseEntity<ApiResponse<EquipmentResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(equipmentService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> doCreateEquipment(
            @Valid @RequestBody CreateEquipmentRequest request) {
        equipmentService.insertEquipment(request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateEquipment(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateEquipmentRequest request) {
        Long id = HashIdUtil.decode(idHash);
        equipmentService.updateEquipment(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/freeze")
    public ResponseEntity<ApiResponse<Void>> freezeEquipment(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        equipmentService.freezeEquipment(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreEquipment(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        equipmentService.restoreEquipment(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @DeleteMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> deleteEquipment(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        equipmentService.deleteEquipment(id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
