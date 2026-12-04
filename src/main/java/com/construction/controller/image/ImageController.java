package com.construction.controller.image;

import com.construction.dao.model.Image;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.image.SearchImageRequest;
import com.construction.dto.response.ImageResponse;
import com.construction.service.image.ImageService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/v1/images")
@RequiredArgsConstructor
@Tag(name = "Image", description = "Quan ly hinh anh (Cloudinary)")
public class ImageController {
    private final ImageService imageService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> doGetImages(SearchImageRequest request) {
        PageResponse<ImageResponse, Image> response = imageService.findImages(request);
        List<ImageResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{idHash}")
    public ResponseEntity<ApiResponse<ImageResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(imageService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Upload hinh anh len Cloudinary")
    public ResponseEntity<ApiResponse<ImageResponse>> doUploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "groupId", required = false) String groupIdHash) {
        Long groupId = groupIdHash != null && !groupIdHash.isBlank()
                ? HashIdUtil.decode(groupIdHash)
                : null;
        return ResponseEntity.ok(ApiResponse.success(imageService.upload(file, groupId)));
    }

    @DeleteMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doDeleteImage(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        imageService.deleteImage(id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
