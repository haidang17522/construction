package com.construction.service.construction.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.MaterialMapper;
import com.construction.dao.model.Material;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateMaterialRequest;
import com.construction.dto.request.construction.SearchMaterialRequest;
import com.construction.dto.request.construction.UpdateMaterialRequest;
import com.construction.dto.response.MaterialResponse;
import com.construction.exception.BusinessException;
import com.construction.service.construction.MaterialService;
import com.construction.service.image.ImageService;
import com.construction.transformation.MaterialMapperStruct;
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
public class MaterialServiceImpl implements MaterialService {
    private final MaterialMapper materialMapper;
    private final MaterialMapperStruct materialMapperStruct;
    private final PagingDelegate pagingDelegate;
    private final ImageService imageService;

    private static final String DEFAULT_ORDER_BY = "UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("code", "CODE"),
            Map.entry("name", "NAME"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<MaterialResponse, Material> findMaterials(SearchMaterialRequest request) {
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
                Integer rn = materialMapper.findRowNumberOfId(focusParams);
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

            List<Material> materials = materialMapper.findDynamicMaterials(params);

            if (CollectionUtils.isEmpty(materials)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<Material> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(materials);
            }

            List<MaterialResponse> responseList = materialMapperStruct.toDTOList(materials);

            PageResponse<MaterialResponse, Material> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> MaterialServiceImpl.findMaterials() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public MaterialResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<Material> list = materialMapper.findDynamicMaterials(map);
        if (!CollectionUtils.isEmpty(list) && list.size() == 1) {
            return materialMapperStruct.toDTO(list.get(0));
        }
        throw new BusinessException(MgmtErrorCode.MATERIAL_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertMaterial(CreateMaterialRequest request) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", request.getCode());
        long count = materialMapper.countDynamicMaterials(map);
        if (count > 0) {
            throw new BusinessException(MgmtErrorCode.MATERIAL_CODE_ALREADY_EXISTS);
        }

        Material material = materialMapperStruct.toEntity(request);
        material.setStatus(BaseStatus.ACTV);
        material.setCreatedBy(AuthUtils.getUserId());
        if (material.getImageId() != null) {
            imageService.findById(material.getImageId());
        }
        int row = materialMapper.insertMaterial(material);
        log.info("[{}]>>> Inserted material with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), material.getId(), row);
        return material.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMaterial(Long id, UpdateMaterialRequest request) {
        Material existing = getMaterialOrThrow(id);
        Material material = materialMapperStruct.toEntity(request);
        material.setId(existing.getId());
        material.setUpdatedBy(AuthUtils.getUserId());

        Long oldImageId = existing.getImageId();
        if (request.getImageId() == null) {
            material.setImageId(oldImageId);
            material.setClearImage(false);
        } else if (request.getImageId().isBlank()) {
            material.setClearImage(true);
            material.setImageId(null);
        } else if (material.getImageId() != null) {
            imageService.findById(material.getImageId());
            material.setClearImage(false);
        }

        int affectedRows = materialMapper.updateMaterial(material);

        if (Boolean.TRUE.equals(material.getClearImage())
                || (material.getImageId() != null && !material.getImageId().equals(oldImageId))) {
            imageService.deleteImageIfExists(oldImageId);
        }
        log.info("[{}]>>> Updated material with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), id, affectedRows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeMaterial(Long id) {
        Material material = getMaterialOrThrow(id);

        if (BaseStatus.FRZU.equals(material.getStatus())) {
            throw new BusinessException(MgmtErrorCode.MATERIAL_ALREADY_FROZEN);
        }
        if (!BaseStatus.ACTV.equals(material.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        material.setStatus(BaseStatus.FRZU);
        material.setUpdatedBy(AuthUtils.getUserId());
        materialMapper.updateMaterial(material);
        log.warn("[{}]>>> Material {} frozen successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreMaterial(Long id) {
        Material material = getMaterialOrThrow(id);

        if (BaseStatus.ACTV.equals(material.getStatus())) {
            throw new BusinessException(MgmtErrorCode.MATERIAL_ALREADY_ACTIVE);
        }
        if (!BaseStatus.FRZU.equals(material.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        material.setStatus(BaseStatus.ACTV);
        material.setUpdatedBy(AuthUtils.getUserId());
        materialMapper.updateMaterial(material);
        log.warn("[{}]>>> Material {} restored successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterial(Long id) {
        Material material = getMaterialOrThrow(id);

        if (BaseStatus.DLTD.equals(material.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        material.setStatus(BaseStatus.DLTD);
        material.setClearImage(true);
        material.setUpdatedBy(AuthUtils.getUserId());
        materialMapper.updateMaterial(material);

        imageService.deleteImageIfExists(material.getImageId());
        log.warn("[{}]>>> Material {} deleted, image cleaned<<<", TraceUtil.getRequestId(), id);
    }

    private Material getMaterialOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        Material material = materialMapper.findByDynamicMaterial(params);
        if (material == null) {
            throw new BusinessException(MgmtErrorCode.MATERIAL_NOT_FOUND);
        }
        return material;
    }
}
