package com.construction.service.image.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.ImageGroupMapper;
import com.construction.dao.mapper.ImageMapper;
import com.construction.dao.model.ImageGroup;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.image.CreateImageGroupRequest;
import com.construction.dto.request.image.SearchImageGroupRequest;
import com.construction.dto.request.image.UpdateImageGroupRequest;
import com.construction.dto.response.ImageGroupResponse;
import com.construction.exception.BusinessException;
import com.construction.service.image.ImageGroupService;
import com.construction.transformation.ImageGroupMapperStruct;
import com.construction.utils.AuthUtils;
import com.construction.utils.HashIdUtil;
import com.construction.utils.PagingUtils;
import com.construction.utils.TraceUtil;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageGroupServiceImpl implements ImageGroupService {
    private final ImageGroupMapper imageGroupMapper;
    private final ImageMapper imageMapper;
    private final ImageGroupMapperStruct imageGroupMapperStruct;
    private final PagingDelegate pagingDelegate;

    private static final String DEFAULT_ORDER_BY = "UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.of(
            "code", "CODE",
            "name", "NAME",
            "status", "STATUS",
            "createdAt", "CREATED_AT",
            "updatedAt", "UPDATED_AT"
    );

    @Override
    public PageResponse<ImageGroupResponse, ImageGroup> findImageGroups(SearchImageGroupRequest request) {
        Map<String, Object> params = request.toMap();

        boolean hasPageNum = request.getPageNum() != null;
        boolean hasPageSize = request.getPageSize() != null;

        if (hasPageNum != hasPageSize) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }
        try {
            String orderBy = PagingUtils.buildOrderBy(
                    request.getSort(),
                    DEFAULT_ORDER_BY,
                    SORT_FIELD_MAP
            );

            if (hasPageNum) {
                pagingDelegate.startPage(request.getPageNum(), request.getPageSize());
            }

            if (orderBy != null && !orderBy.isBlank()) {
                PageMethod.orderBy(orderBy);
            }

            List<ImageGroup> groups = imageGroupMapper.findDynamicImageGroups(params);

            if (CollectionUtils.isEmpty(groups)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<ImageGroup> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(groups);
            }

            PageResponse<ImageGroupResponse, ImageGroup> response = new PageResponse<>();
            response.setList(imageGroupMapperStruct.toDTOList(groups));
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ImageGroupServiceImpl.findImageGroups() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public ImageGroupResponse findById(Long id) {
        ImageGroup group = getGroupOrThrow(id);
        return imageGroupMapperStruct.toDTO(group);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertImageGroup(CreateImageGroupRequest request) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", request.getCode());
        long count = imageGroupMapper.countDynamicImageGroups(map);
        if (count > 0) {
            throw new BusinessException(MgmtErrorCode.IMAGE_GROUP_CODE_ALREADY_EXISTS);
        }

        ImageGroup group = imageGroupMapperStruct.toEntity(request);
        group.setStatus(BaseStatus.ACTV);
        group.setCreatedBy(AuthUtils.getUserId());
        int row = imageGroupMapper.insertImageGroup(group);
        log.info("[{}]>>> Inserted image group id={}, rows={}",
                TraceUtil.getRequestId(), group.getId(), row);
        return group.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateImageGroup(Long id, UpdateImageGroupRequest request) {
        ImageGroup existing = getGroupOrThrow(id);
        ImageGroup group = imageGroupMapperStruct.toEntity(request);
        group.setId(existing.getId());
        group.setUpdatedBy(AuthUtils.getUserId());
        int row = imageGroupMapper.updateImageGroup(group);
        log.info("[{}]>>> Updated image group id={}, rows={}",
                TraceUtil.getRequestId(), id, row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteImageGroup(Long id) {
        ImageGroup existing = getGroupOrThrow(id);

        Map<String, Object> imageParams = new HashMap<>();
        imageParams.put("groupId", id);
        imageParams.put("status", BaseStatus.ACTV);
        Long imageCount = imageMapper.countDynamicImages(imageParams);
        if (imageCount != null && imageCount > 0) {
            throw new BusinessException(ErrorCode.CMN_DATA_EXISTS);
        }

        int row = imageGroupMapper.deleteImageGroup(id);
        log.warn("[{}]>>> Deleted image group id={}, rows={}",
                TraceUtil.getRequestId(), id, row);
    }

    private ImageGroup getGroupOrThrow(Long id) {
        ImageGroup group = imageGroupMapper.findByDynamicImageGroup(Map.of("id", id));
        if (group == null) {
            throw new BusinessException(MgmtErrorCode.IMAGE_GROUP_NOT_FOUND);
        }
        return group;
    }
}
