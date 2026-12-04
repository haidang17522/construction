package com.construction.controller.construction;

import com.construction.dao.model.QualityInspection;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateQualityRequest;
import com.construction.dto.request.construction.SearchQualityRequest;
import com.construction.dto.request.construction.UpdateQualityRequest;
import com.construction.dto.response.QualityResponse;
import com.construction.service.construction.QualityService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Quality", description = "Quan ly kiem tra chat luong")
public class QualityController {
    private final QualityService qualityService;

    @GetMapping("/quality-inspections")
    public ResponseEntity<ApiResponse<Object>> doGetInspections(SearchQualityRequest request) {
        PageResponse<QualityResponse, QualityInspection> response =
                qualityService.findInspections(request);
        List<QualityResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/quality-inspections/{idHash}")
    public ResponseEntity<ApiResponse<QualityResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(qualityService.findById(id)));
    }

    @PostMapping("/constructions/{constructionIdHash}/quality-inspections")
    public ResponseEntity<ApiResponse<Void>> doCreateInspection(
            @PathVariable String constructionIdHash,
            @Valid @RequestBody CreateQualityRequest request) {
        Long constructionId = HashIdUtil.decode(constructionIdHash);
        qualityService.createInspection(constructionId, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/quality-inspections/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateInspection(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateQualityRequest request) {
        Long id = HashIdUtil.decode(idHash);
        qualityService.updateInspection(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
