package com.construction.service.image;

import com.construction.dao.model.Image;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.image.SearchImageRequest;
import com.construction.dto.response.ImageResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ImageService {

    PageResponse<ImageResponse, Image> findImages(SearchImageRequest request);

    ImageResponse findById(Long id);

    /**
     * Upload file len Cloudinary va luu vao bang IMAGES.
     */
    ImageResponse upload(MultipartFile file, Long groupId);

    /**
     * Xoa hinh anh tren Cloudinary va xoa record trong DB.
     */
    void deleteImage(Long id);

    /**
     * Xoa hinh anh neu co (dung khi xoa parent record). Khong throw neu khong co.
     */
    void deleteImageIfExists(Long imageId);
}
