package com.construction.controller.construction;

import com.construction.dao.model.ConstructionProgress;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateProgressRequest;
import com.construction.dto.request.construction.SearchProgressRequest;
import com.construction.dto.request.construction.UpdateProgressRequest;
import com.construction.dto.response.ProgressResponse;
import com.construction.service.construction.ProgressService;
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
@Tag(name = "Progress", description = "Quan ly tien do cong trinh")
public class ProgressController {
    private final ProgressService progressService;

    @GetMapping("/progresses")
    public ResponseEntity<ApiResponse<Object>> doGetProgresses(SearchProgressRequest request) {
        PageResponse<ProgressResponse, ConstructionProgress> response =
                progressService.findProgresses(request);
        List<ProgressResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/progresses/{idHash}")
    public ResponseEntity<ApiResponse<ProgressResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(progressService.findById(id)));
    }

    @PostMapping("/constructions/{constructionIdHash}/progresses")
    public ResponseEntity<ApiResponse<Void>> doCreateProgress(
            @PathVariable String constructionIdHash,
            @Valid @RequestBody CreateProgressRequest request) {
        Long constructionId = HashIdUtil.decode(constructionIdHash);
        progressService.createProgress(constructionId, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/progresses/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateProgress(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateProgressRequest request) {
        Long id = HashIdUtil.decode(idHash);
        progressService.updateProgress(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
