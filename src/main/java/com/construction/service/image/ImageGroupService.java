package com.construction.service.image;

import com.construction.dao.model.ImageGroup;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.image.CreateImageGroupRequest;
import com.construction.dto.request.image.SearchImageGroupRequest;
import com.construction.dto.request.image.UpdateImageGroupRequest;
import com.construction.dto.response.ImageGroupResponse;

public interface ImageGroupService {

    PageResponse<ImageGroupResponse, ImageGroup> findImageGroups(SearchImageGroupRequest request);

    ImageGroupResponse findById(Long id);

    Long insertImageGroup(CreateImageGroupRequest request);

    void updateImageGroup(Long id, UpdateImageGroupRequest request);

    void deleteImageGroup(Long id);
}
