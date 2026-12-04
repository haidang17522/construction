package com.construction.service.construction.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.ConstructionCostMapper;
import com.construction.dao.mapper.ConstructionMapper;
import com.construction.dao.model.Construction;
import com.construction.dao.model.ConstructionCost;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateCostRequest;
import com.construction.dto.request.construction.SearchCostRequest;
import com.construction.dto.request.construction.UpdateCostRequest;
import com.construction.dto.response.CostResponse;
import com.construction.exception.BusinessException;
import com.construction.service.construction.CostService;
import com.construction.transformation.CostMapperStruct;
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
public class CostServiceImpl implements CostService {
    private final ConstructionCostMapper costMapper;
    private final ConstructionMapper constructionMapper;
    private final CostMapperStruct costMapperStruct;
    private final PagingDelegate pagingDelegate;

    private static final String DEFAULT_ORDER_BY = "COST_DATE DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("costDate", "COST_DATE"),
            Map.entry("costType", "COST_TYPE"),
            Map.entry("amount", "AMOUNT"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<CostResponse, ConstructionCost> findCosts(SearchCostRequest request) {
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
                Integer rn = costMapper.findRowNumberOfId(focusParams);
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

            List<ConstructionCost> costs = costMapper.findDynamicCosts(params);

            if (CollectionUtils.isEmpty(costs)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<ConstructionCost> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(costs);
            }

            List<CostResponse> responseList = costMapperStruct.toDTOList(costs);
            enrichWithConstructionInfo(responseList);

            PageResponse<CostResponse, ConstructionCost> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> CostServiceImpl.findCosts() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public CostResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<ConstructionCost> list = costMapper.findDynamicCosts(map);
        if (!CollectionUtils.isEmpty(list) && list.size() == 1) {
            CostResponse response = costMapperStruct.toDTO(list.get(0));
            enrichWithConstructionInfo(List.of(response));
            return response;
        }
        throw new BusinessException(MgmtErrorCode.COST_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCost(Long constructionId, CreateCostRequest request) {
        Construction construction = getConstructionOrThrow(constructionId);

        if (request.getCostDate() == null) {
            request.setCostDate(LocalDate.now());
        }

        ConstructionCost cost = costMapperStruct.toEntity(request);
        cost.setConstructionId(construction.getId());
        cost.setStatus(BaseStatus.ACTV);
        cost.setCreatedBy(AuthUtils.getUserId());
        int row = costMapper.insertCost(cost);
        log.info("[{}]>>> Inserted cost with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), cost.getId(), row);
        return cost.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCost(Long id, UpdateCostRequest request) {
        ConstructionCost existing = getCostOrThrow(id);
        ConstructionCost cost = costMapperStruct.toEntity(request);
        cost.setId(existing.getId());
        cost.setUpdatedBy(AuthUtils.getUserId());
        int affectedRows = costMapper.updateCost(cost);
        log.info("[{}]>>> Updated cost with id: {}, affected rows: {}",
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

    private ConstructionCost getCostOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        ConstructionCost cost = costMapper.findByDynamicCost(params);
        if (cost == null) {
            throw new BusinessException(MgmtErrorCode.COST_NOT_FOUND);
        }
        return cost;
    }

    private void enrichWithConstructionInfo(List<CostResponse> responses) {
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
