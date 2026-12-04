package com.construction.controller.construction;

import com.construction.dao.model.Material;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateMaterialRequest;
import com.construction.dto.request.construction.SearchMaterialRequest;
import com.construction.dto.request.construction.UpdateMaterialRequest;
import com.construction.dto.response.MaterialResponse;
import com.construction.service.construction.MaterialService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/materials")
@RequiredArgsConstructor
@Tag(name = "Material", description = "Quan ly vat tu")
public class MaterialController {
    private final MaterialService materialService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> doGetMaterials(SearchMaterialRequest request) {
        PageResponse<MaterialResponse, Material> response = materialService.findMaterials(request);
        List<MaterialResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{idHash}")
    public ResponseEntity<ApiResponse<MaterialResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(materialService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> doCreateMaterial(
            @Valid @RequestBody CreateMaterialRequest request) {
        materialService.insertMaterial(request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateMaterial(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateMaterialRequest request) {
        Long id = HashIdUtil.decode(idHash);
        materialService.updateMaterial(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/freeze")
    public ResponseEntity<ApiResponse<Void>> freezeMaterial(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        materialService.freezeMaterial(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreMaterial(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        materialService.restoreMaterial(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @DeleteMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> deleteMaterial(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        materialService.deleteMaterial(id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
