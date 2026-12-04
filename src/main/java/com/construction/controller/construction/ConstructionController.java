package com.construction.controller.construction;

import com.construction.dao.model.Construction;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateConstructionRequest;
import com.construction.dto.request.construction.SearchConstructionRequest;
import com.construction.dto.request.construction.UpdateConstructionRequest;
import com.construction.dto.response.ConstructionResponse;
import com.construction.service.construction.ConstructionService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/constructions")
@RequiredArgsConstructor
@Tag(name = "Construction", description = "Quan ly cong trinh")
public class ConstructionController {
    private final ConstructionService constructionService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> doGetConstructions(SearchConstructionRequest request) {
        PageResponse<ConstructionResponse, Construction> response =
                constructionService.findConstructions(request);
        List<ConstructionResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{idHash}")
    public ResponseEntity<ApiResponse<ConstructionResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(constructionService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> doCreateConstruction(
            @Valid @RequestBody CreateConstructionRequest request) {
        constructionService.insertConstruction(request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateConstruction(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateConstructionRequest request) {
        Long id = HashIdUtil.decode(idHash);
        constructionService.updateConstruction(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/freeze")
    public ResponseEntity<ApiResponse<Void>> freezeConstruction(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        constructionService.freezeConstruction(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreConstruction(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        constructionService.restoreConstruction(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @DeleteMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> deleteConstruction(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        constructionService.deleteConstruction(id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
