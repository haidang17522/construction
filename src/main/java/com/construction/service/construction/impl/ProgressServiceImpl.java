package com.construction.service.construction.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.ConstructionMapper;
import com.construction.dao.mapper.ConstructionProgressMapper;
import com.construction.dao.model.Construction;
import com.construction.dao.model.ConstructionProgress;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateProgressRequest;
import com.construction.dto.request.construction.SearchProgressRequest;
import com.construction.dto.request.construction.UpdateProgressRequest;
import com.construction.dto.response.ProgressResponse;
import com.construction.exception.BusinessException;
import com.construction.service.construction.ProgressService;
import com.construction.transformation.ProgressMapperStruct;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {
    private final ConstructionProgressMapper progressMapper;
    private final ConstructionMapper constructionMapper;
    private final ProgressMapperStruct progressMapperStruct;
    private final PagingDelegate pagingDelegate;

    private static final String DEFAULT_ORDER_BY = "PROGRESS_DATE DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("progressDate", "PROGRESS_DATE"),
            Map.entry("percentComplete", "PERCENT_COMPLETE"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<ProgressResponse, ConstructionProgress> findProgresses(SearchProgressRequest request) {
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
                Integer rn = progressMapper.findRowNumberOfId(focusParams);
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

            List<ConstructionProgress> progresses = progressMapper.findDynamicProgresses(params);

            if (CollectionUtils.isEmpty(progresses)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<ConstructionProgress> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(progresses);
            }

            List<ProgressResponse> responseList = progressMapperStruct.toDTOList(progresses);
            enrichWithConstructionInfo(responseList);

            PageResponse<ProgressResponse, ConstructionProgress> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> ProgressServiceImpl.findProgresses() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public ProgressResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<ConstructionProgress> list = progressMapper.findDynamicProgresses(map);
        if (!CollectionUtils.isEmpty(list) && list.size() == 1) {
            ProgressResponse response = progressMapperStruct.toDTO(list.get(0));
            enrichWithConstructionInfo(List.of(response));
            return response;
        }
        throw new BusinessException(MgmtErrorCode.PROGRESS_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProgress(Long constructionId, CreateProgressRequest request) {
        Construction construction = getConstructionOrThrow(constructionId);
        validatePercent(request.getPercentComplete());

        if (request.getProgressDate() == null) {
            request.setProgressDate(LocalDate.now());
        }

        ConstructionProgress progress = progressMapperStruct.toEntity(request);
        progress.setConstructionId(construction.getId());
        progress.setCreatedBy(AuthUtils.getUserId());
        int row = progressMapper.insertProgress(progress);
        log.info("[{}]>>> Inserted progress with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), progress.getId(), row);

        if (request.getPercentComplete() != null) {
            Construction update = new Construction();
            update.setId(construction.getId());
            update.setProgressPercent(request.getPercentComplete());
            update.setUpdatedBy(AuthUtils.getUserId());
            constructionMapper.updateConstruction(update);
        }

        return progress.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long id, UpdateProgressRequest request) {
        ConstructionProgress existing = getProgressOrThrow(id);
        validatePercent(request.getPercentComplete());

        ConstructionProgress progress = progressMapperStruct.toEntity(request);
        progress.setId(existing.getId());
        progress.setUpdatedBy(AuthUtils.getUserId());
        int affectedRows = progressMapper.updateProgress(progress);
        log.info("[{}]>>> Updated progress with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), id, affectedRows);

        if (request.getPercentComplete() != null) {
            Construction update = new Construction();
            update.setId(existing.getConstructionId());
            update.setProgressPercent(request.getPercentComplete());
            update.setUpdatedBy(AuthUtils.getUserId());
            constructionMapper.updateConstruction(update);
        }
    }

    private void validatePercent(BigDecimal percent) {
        if (percent != null && (percent.compareTo(BigDecimal.ZERO) < 0
                || percent.compareTo(new BigDecimal("100")) > 0)) {
            throw new BusinessException(MgmtErrorCode.PROGRESS_PERCENT_INVALID);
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

    private ConstructionProgress getProgressOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        ConstructionProgress progress = progressMapper.findByDynamicProgress(params);
        if (progress == null) {
            throw new BusinessException(MgmtErrorCode.PROGRESS_NOT_FOUND);
        }
        return progress;
    }

    private void enrichWithConstructionInfo(List<ProgressResponse> responses) {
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
