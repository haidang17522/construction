package com.construction.service.construction.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.ConstructionMapper;
import com.construction.dao.mapper.QualityInspectionMapper;
import com.construction.dao.model.Construction;
import com.construction.dao.model.QualityInspection;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateQualityRequest;
import com.construction.dto.request.construction.SearchQualityRequest;
import com.construction.dto.request.construction.UpdateQualityRequest;
import com.construction.dto.response.QualityResponse;
import com.construction.exception.BusinessException;
import com.construction.service.construction.QualityService;
import com.construction.transformation.QualityMapperStruct;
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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class QualityServiceImpl implements QualityService {
    private final QualityInspectionMapper qualityMapper;
    private final ConstructionMapper constructionMapper;
    private final QualityMapperStruct qualityMapperStruct;
    private final PagingDelegate pagingDelegate;

    private static final String DEFAULT_ORDER_BY = "INSPECTION_DATE DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("inspectionDate", "INSPECTION_DATE"),
            Map.entry("result", "RESULT"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<QualityResponse, QualityInspection> findInspections(SearchQualityRequest request) {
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
                Integer rn = qualityMapper.findRowNumberOfId(focusParams);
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

            List<QualityInspection> inspections = qualityMapper.findDynamicInspections(params);

            if (CollectionUtils.isEmpty(inspections)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<QualityInspection> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(inspections);
            }

            List<QualityResponse> responseList = qualityMapperStruct.toDTOList(inspections);
            enrichWithConstructionInfo(responseList);

            PageResponse<QualityResponse, QualityInspection> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> QualityServiceImpl.findInspections() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public QualityResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<QualityInspection> list = qualityMapper.findDynamicInspections(map);
        if (!CollectionUtils.isEmpty(list) && list.size() == 1) {
            QualityResponse response = qualityMapperStruct.toDTO(list.get(0));
            enrichWithConstructionInfo(List.of(response));
            return response;
        }
        throw new BusinessException(MgmtErrorCode.QUALITY_INSPECTION_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInspection(Long constructionId, CreateQualityRequest request) {
        Construction construction = getConstructionOrThrow(constructionId);

        if (request.getInspectionDate() == null) {
            request.setInspectionDate(LocalDate.now());
        }

        QualityInspection inspection = qualityMapperStruct.toEntity(request);
        inspection.setConstructionId(construction.getId());
        inspection.setStatus(BaseStatus.ACTV);
        inspection.setCreatedBy(AuthUtils.getUserId());
        int row = qualityMapper.insertInspection(inspection);
        log.info("[{}]>>> Inserted quality inspection with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), inspection.getId(), row);
        return inspection.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInspection(Long id, UpdateQualityRequest request) {
        QualityInspection existing = getInspectionOrThrow(id);
        QualityInspection inspection = qualityMapperStruct.toEntity(request);
        inspection.setId(existing.getId());
        inspection.setUpdatedBy(AuthUtils.getUserId());
        int affectedRows = qualityMapper.updateInspection(inspection);
        log.info("[{}]>>> Updated quality inspection with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), id, affectedRows);
    }

    private Construction getConstructionOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        Construction construction = constructionMapper.findByDynamicConstruction(params);
        if (construction == null) {
            throw new BusinessException(MgmtErrorCode.CONSTRUCTION_NOT_FOUND);
        }
        return construction;
    }

    private QualityInspection getInspectionOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        QualityInspection inspection = qualityMapper.findByDynamicInspection(params);
        if (inspection == null) {
            throw new BusinessException(MgmtErrorCode.QUALITY_INSPECTION_NOT_FOUND);
        }
        return inspection;
    }

    private void enrichWithConstructionInfo(List<QualityResponse> responses) {
        if (CollectionUtils.isEmpty(responses)) {
            return;
        }
        responses.forEach(r -> {
            if (StringUtils.isNotBlank(r.getConstructionIdHashed())) {
                Long constructionId = HashIdUtil.decode(r.getConstructionIdHashed());
                Map<String, Object> params = Map.of("id", constructionId);
                Construction construction = constructionMapper.findByDynamicConstruction(params);
                if (construction != null) {
                    r.setConstructionCode(construction.getCode());
                    r.setConstructionName(construction.getName());
                }
            }
        });
    }
}
