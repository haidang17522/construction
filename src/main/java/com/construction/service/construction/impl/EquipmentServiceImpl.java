package com.construction.service.construction.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.EquipmentMapper;
import com.construction.dao.model.Equipment;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.construction.CreateEquipmentRequest;
import com.construction.dto.request.construction.SearchEquipmentRequest;
import com.construction.dto.request.construction.UpdateEquipmentRequest;
import com.construction.dto.response.EquipmentResponse;
import com.construction.exception.BusinessException;
import com.construction.service.construction.EquipmentService;
import com.construction.service.image.ImageService;
import com.construction.transformation.EquipmentMapperStruct;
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
public class EquipmentServiceImpl implements EquipmentService {
    private final EquipmentMapper equipmentMapper;
    private final EquipmentMapperStruct equipmentMapperStruct;
    private final PagingDelegate pagingDelegate;
    private final ImageService imageService;

    private static final String DEFAULT_ORDER_BY = "UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("code", "CODE"),
            Map.entry("name", "NAME"),
            Map.entry("equipmentType", "EQUIPMENT_TYPE"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<EquipmentResponse, Equipment> findEquipments(SearchEquipmentRequest request) {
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
                Integer rn = equipmentMapper.findRowNumberOfId(focusParams);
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

            List<Equipment> equipments = equipmentMapper.findDynamicEquipments(params);

            if (CollectionUtils.isEmpty(equipments)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<Equipment> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(equipments);
            }

            List<EquipmentResponse> responseList = equipmentMapperStruct.toDTOList(equipments);

            PageResponse<EquipmentResponse, Equipment> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> EquipmentServiceImpl.findEquipments() ERROR: {}",
                    TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public EquipmentResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<Equipment> list = equipmentMapper.findDynamicEquipments(map);
        if (!CollectionUtils.isEmpty(list) && list.size() == 1) {
            return equipmentMapperStruct.toDTO(list.get(0));
        }
        throw new BusinessException(MgmtErrorCode.EQUIPMENT_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertEquipment(CreateEquipmentRequest request) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", request.getCode());
        long count = equipmentMapper.countDynamicEquipments(map);
        if (count > 0) {
            throw new BusinessException(MgmtErrorCode.EQUIPMENT_CODE_ALREADY_EXISTS);
        }

        Equipment equipment = equipmentMapperStruct.toEntity(request);
        equipment.setStatus(BaseStatus.ACTV);
        equipment.setCreatedBy(AuthUtils.getUserId());
        if (equipment.getImageId() != null) {
            imageService.findById(equipment.getImageId());
        }
        int row = equipmentMapper.insertEquipment(equipment);
        log.info("[{}]>>> Inserted equipment with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), equipment.getId(), row);
        return equipment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEquipment(Long id, UpdateEquipmentRequest request) {
        Equipment existing = getEquipmentOrThrow(id);
        Equipment equipment = equipmentMapperStruct.toEntity(request);
        equipment.setId(existing.getId());
        equipment.setUpdatedBy(AuthUtils.getUserId());

        Long oldImageId = existing.getImageId();
        if (request.getImageId() == null) {
            equipment.setImageId(oldImageId);
            equipment.setClearImage(false);
        } else if (request.getImageId().isBlank()) {
            equipment.setClearImage(true);
            equipment.setImageId(null);
        } else if (equipment.getImageId() != null) {
            imageService.findById(equipment.getImageId());
            equipment.setClearImage(false);
        }

        int affectedRows = equipmentMapper.updateEquipment(equipment);

        if (Boolean.TRUE.equals(equipment.getClearImage())
                || (equipment.getImageId() != null && !equipment.getImageId().equals(oldImageId))) {
            imageService.deleteImageIfExists(oldImageId);
        }
        log.info("[{}]>>> Updated equipment with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), id, affectedRows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeEquipment(Long id) {
        Equipment equipment = getEquipmentOrThrow(id);

        if (BaseStatus.FRZU.equals(equipment.getStatus())) {
            throw new BusinessException(MgmtErrorCode.EQUIPMENT_ALREADY_FROZEN);
        }
        if (!BaseStatus.ACTV.equals(equipment.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        equipment.setStatus(BaseStatus.FRZU);
        equipment.setUpdatedBy(AuthUtils.getUserId());
        equipmentMapper.updateEquipment(equipment);
        log.warn("[{}]>>> Equipment {} frozen successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreEquipment(Long id) {
        Equipment equipment = getEquipmentOrThrow(id);

        if (BaseStatus.ACTV.equals(equipment.getStatus())) {
            throw new BusinessException(MgmtErrorCode.EQUIPMENT_ALREADY_ACTIVE);
        }
        if (!BaseStatus.FRZU.equals(equipment.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        equipment.setStatus(BaseStatus.ACTV);
        equipment.setUpdatedBy(AuthUtils.getUserId());
        equipmentMapper.updateEquipment(equipment);
        log.warn("[{}]>>> Equipment {} restored successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEquipment(Long id) {
        Equipment equipment = getEquipmentOrThrow(id);

        if (BaseStatus.DLTD.equals(equipment.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        equipment.setStatus(BaseStatus.DLTD);
        equipment.setClearImage(true);
        equipment.setUpdatedBy(AuthUtils.getUserId());
        equipmentMapper.updateEquipment(equipment);

        imageService.deleteImageIfExists(equipment.getImageId());
        log.warn("[{}]>>> Equipment {} deleted, image cleaned<<<", TraceUtil.getRequestId(), id);
    }

    private Equipment getEquipmentOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        Equipment equipment = equipmentMapper.findByDynamicEquipment(params);
        if (equipment == null) {
            throw new BusinessException(MgmtErrorCode.EQUIPMENT_NOT_FOUND);
        }
        return equipment;
    }
}
