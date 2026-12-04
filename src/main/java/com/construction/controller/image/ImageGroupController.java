package com.construction.controller.image;

import com.construction.dao.model.ImageGroup;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.image.CreateImageGroupRequest;
import com.construction.dto.request.image.SearchImageGroupRequest;
import com.construction.dto.request.image.UpdateImageGroupRequest;
import com.construction.dto.response.ImageGroupResponse;
import com.construction.service.image.ImageGroupService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/image-groups")
@RequiredArgsConstructor
@Tag(name = "ImageGroup", description = "Quan ly nhom hinh anh")
public class ImageGroupController {
    private final ImageGroupService imageGroupService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> doGetImageGroups(SearchImageGroupRequest request) {
        PageResponse<ImageGroupResponse, ImageGroup> response =
                imageGroupService.findImageGroups(request);
        List<ImageGroupResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{idHash}")
    public ResponseEntity<ApiResponse<ImageGroupResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(imageGroupService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> doCreateImageGroup(
            @Valid @RequestBody CreateImageGroupRequest request) {
        imageGroupService.insertImageGroup(request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateImageGroup(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateImageGroupRequest request) {
        Long id = HashIdUtil.decode(idHash);
        imageGroupService.updateImageGroup(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @DeleteMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doDeleteImageGroup(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        imageGroupService.deleteImageGroup(id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
