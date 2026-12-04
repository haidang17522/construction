package com.construction.service.construction.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.ConstructionMapper;
import com.construction.dao.model.Construction;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateConstructionRequest;
import com.construction.dto.request.construction.SearchConstructionRequest;
import com.construction.dto.request.construction.UpdateConstructionRequest;
import com.construction.dto.response.ConstructionResponse;
import com.construction.exception.BusinessException;
import com.construction.service.construction.ConstructionService;
import com.construction.service.image.ImageService;
import com.construction.transformation.ConstructionMapperStruct;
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
public class ConstructionServiceImpl implements ConstructionService {
    private final ConstructionMapper constructionMapper;
    private final ConstructionMapperStruct constructionMapperStruct;
    private final PagingDelegate pagingDelegate;
    private final ImageService imageService;

    private static final String DEFAULT_ORDER_BY = "UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("code", "CODE"),
            Map.entry("name", "NAME"),
            Map.entry("startDate", "START_DATE"),
            Map.entry("endDate", "END_DATE"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<ConstructionResponse, Construction> findConstructions(SearchConstructionRequest request) {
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

            if (request.getFocusId() != null && hasPageNum) {
                Map<String, Object> focusParams = new HashMap<>(params);
                focusParams.put("orderBy", orderBy);
                focusParams.put("focusId", HashIdUtil.decode(request.getFocusId()));
                Integer rn = constructionMapper.findRowNumberOfId(focusParams);
                if (rn != null) {
                    request.setPageNum((int) Math.ceil((double) rn / request.getPageSize()));
                }
            }

            if (hasPageNum) {
                pagingDelegate.startPage(request.getPageNum(), request.getPageSize());
            }

            if (StringUtils.isNotBlank(orderBy)) {
                PageMethod.orderBy(orderBy);
            }

            List<Construction> constructions = constructionMapper.findDynamicConstructions(params);

            if (CollectionUtils.isEmpty(constructions)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<Construction> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(constructions);
            }

            List<ConstructionResponse> responseList = constructionMapperStruct.toDTOList(constructions);

            PageResponse<ConstructionResponse, Construction> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ConstructionServiceImpl.findConstructions() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public ConstructionResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<Construction> list = constructionMapper.findDynamicConstructions(map);
        if (!CollectionUtils.isEmpty(list) && list.size() == 1) {
            return constructionMapperStruct.toDTO(list.get(0));
        }
        throw new BusinessException(MgmtErrorCode.CONSTRUCTION_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertConstruction(CreateConstructionRequest request) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", request.getCode());
        long count = constructionMapper.countDynamicConstructions(map);
        if (count > 0) {
            throw new BusinessException(MgmtErrorCode.CONSTRUCTION_CODE_ALREADY_EXISTS);
        }

        validateDateRange(request.getStartDate(), request.getEndDate());

        Construction construction = constructionMapperStruct.toEntity(request);
        construction.setStatus(BaseStatus.ACTV);
        construction.setProgressPercent(java.math.BigDecimal.ZERO);
        construction.setCreatedBy(AuthUtils.getUserId());
        if (construction.getImageId() != null) {
            imageService.findById(construction.getImageId());
        }
        int row = constructionMapper.insertConstruction(construction);
        log.info("[{}]>>> Inserted construction with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), construction.getId(), row);
        return construction.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConstruction(Long id, UpdateConstructionRequest request) {
        Construction existing = getConstructionOrThrow(id);

        validateDateRange(
                request.getStartDate() != null ? request.getStartDate() : existing.getStartDate(),
                request.getEndDate() != null ? request.getEndDate() : existing.getEndDate()
        );

        Construction construction = constructionMapperStruct.toEntity(request);
        construction.setId(existing.getId());
        construction.setUpdatedBy(AuthUtils.getUserId());

        Long oldImageId = existing.getImageId();
        if (request.getImageId() == null) {
            construction.setImageId(oldImageId);
            construction.setClearImage(false);
        } else if (request.getImageId().isBlank()) {
            construction.setClearImage(true);
            construction.setImageId(null);
        } else if (construction.getImageId() != null) {
            imageService.findById(construction.getImageId());
            construction.setClearImage(false);
        }

        int affectedRows = constructionMapper.updateConstruction(construction);

        if (Boolean.TRUE.equals(construction.getClearImage())
                || (construction.getImageId() != null && !construction.getImageId().equals(oldImageId))) {
            imageService.deleteImageIfExists(oldImageId);
        }
        log.info("[{}]>>> Updated construction with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), id, affectedRows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeConstruction(Long id) {
        Construction construction = getConstructionOrThrow(id);

        if (BaseStatus.FRZU.equals(construction.getStatus())) {
            throw new BusinessException(MgmtErrorCode.CONSTRUCTION_ALREADY_FROZEN);
        }
        if (!BaseStatus.ACTV.equals(construction.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        construction.setStatus(BaseStatus.FRZU);
        construction.setUpdatedBy(AuthUtils.getUserId());
        constructionMapper.updateConstruction(construction);
        log.warn("[{}]>>> Construction {} frozen successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreConstruction(Long id) {
        Construction construction = getConstructionOrThrow(id);

        if (BaseStatus.ACTV.equals(construction.getStatus())) {
            throw new BusinessException(MgmtErrorCode.CONSTRUCTION_ALREADY_ACTIVE);
        }
        if (!BaseStatus.FRZU.equals(construction.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        construction.setStatus(BaseStatus.ACTV);
        construction.setUpdatedBy(AuthUtils.getUserId());
        constructionMapper.updateConstruction(construction);
        log.warn("[{}]>>> Construction {} restored successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConstruction(Long id) {
        Construction construction = getConstructionOrThrow(id);

        if (BaseStatus.DLTD.equals(construction.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        construction.setStatus(BaseStatus.DLTD);
        construction.setClearImage(true);
        construction.setUpdatedBy(AuthUtils.getUserId());
        constructionMapper.updateConstruction(construction);

        imageService.deleteImageIfExists(construction.getImageId());
        log.warn("[{}]>>> Construction {} deleted, image cleaned<<<", TraceUtil.getRequestId(), id);
    }
    private void validateDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException(MgmtErrorCode.CONSTRUCTION_INVALID_DATE_RANGE);
        }
    }

    private Construction getConstructionOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        Construction construction = constructionMapper.findByDynamicConstruction(params);
        if (construction == null) {
            throw new BusinessException(MgmtErrorCode.CONSTRUCTION_NOT_FOUND);
        }
        return construction;
    }
}
