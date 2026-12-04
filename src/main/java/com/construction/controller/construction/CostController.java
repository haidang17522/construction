package com.construction.controller.construction;

import com.construction.dao.model.ConstructionCost;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateCostRequest;
import com.construction.dto.request.construction.SearchCostRequest;
import com.construction.dto.request.construction.UpdateCostRequest;
import com.construction.dto.response.CostResponse;
import com.construction.service.construction.CostService;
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
@Tag(name = "Cost", description = "Quan ly chi phi cong trinh")
public class CostController {
    private final CostService costService;

    @GetMapping("/costs")
    public ResponseEntity<ApiResponse<Object>> doGetCosts(SearchCostRequest request) {
        PageResponse<CostResponse, ConstructionCost> response = costService.findCosts(request);
        List<CostResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/costs/{idHash}")
    public ResponseEntity<ApiResponse<CostResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(costService.findById(id)));
    }

    @PostMapping("/constructions/{constructionIdHash}/costs")
    public ResponseEntity<ApiResponse<Void>> doCreateCost(
            @PathVariable String constructionIdHash,
            @Valid @RequestBody CreateCostRequest request) {
        Long constructionId = HashIdUtil.decode(constructionIdHash);
        costService.createCost(constructionId, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/costs/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateCost(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateCostRequest request) {
        Long id = HashIdUtil.decode(idHash);
        costService.updateCost(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
