package com.construction.service.staff.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.StaffMapper;
import com.construction.dao.model.Staff;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.staff.CreateStaffRequest;
import com.construction.dto.request.staff.SearchStaffRequest;
import com.construction.dto.request.staff.UpdateStaffRequest;
import com.construction.dto.response.StaffResponse;
import com.construction.exception.BusinessException;
import com.construction.service.image.ImageService;
import com.construction.service.staff.StaffService;
import com.construction.transformation.StaffMapperStruct;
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
public class StaffServiceImpl implements StaffService {
    private final StaffMapper staffMapper;
    private final StaffMapperStruct staffMapperStruct;
    private final PagingDelegate pagingDelegate;
    private final ImageService imageService;

    private static final String DEFAULT_ORDER_BY = "UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("code", "CODE"),
            Map.entry("fullName", "FULL_NAME"),
            Map.entry("department", "DEPARTMENT"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<StaffResponse, Staff> findStaffs(SearchStaffRequest request) {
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
                Integer rn = staffMapper.findRowNumberOfId(focusParams);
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

            List<Staff> staffs = staffMapper.findDynamicStaffs(params);

            if (CollectionUtils.isEmpty(staffs)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<Staff> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(staffs);
            }

            List<StaffResponse> responseList = staffMapperStruct.toDTOList(staffs);

            PageResponse<StaffResponse, Staff> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> StaffServiceImpl.findStaffs() ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public StaffResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<Staff> staffs = staffMapper.findDynamicStaffs(map);
        if (!CollectionUtils.isEmpty(staffs) && staffs.size() == 1) {
            return staffMapperStruct.toDTO(staffs.get(0));
        }
        throw new BusinessException(MgmtErrorCode.STAFF_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertStaff(CreateStaffRequest request) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", request.getCode());
        long count = staffMapper.countDynamicStaffs(map);
        if (count > 0) {
            throw new BusinessException(MgmtErrorCode.STAFF_CODE_ALREADY_EXISTS);
        }

        Staff staff = staffMapperStruct.toEntity(request);
        staff.setStatus(BaseStatus.ACTV);
        staff.setCreatedBy(AuthUtils.getUserId());
        if (staff.getImageId() != null) {
            imageService.findById(staff.getImageId());
        }
        int row = staffMapper.insertStaff(staff);
        log.info("[{}]>>> Inserted staff with id: {}, affected rows: {}", TraceUtil.getRequestId(), staff.getId(), row);
        return staff.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStaff(Long id, UpdateStaffRequest request) {
        Staff existing = getStaffOrThrow(id);
        Staff staff = staffMapperStruct.toEntity(request);
        staff.setId(existing.getId());
        staff.setUpdatedBy(AuthUtils.getUserId());

        Long oldImageId = existing.getImageId();
        if (request.getImageId() == null) {
            staff.setImageId(oldImageId);
            staff.setClearImage(false);
        } else if (request.getImageId().isBlank()) {
            staff.setClearImage(true);
            staff.setImageId(null);
        } else if (staff.getImageId() != null) {
            imageService.findById(staff.getImageId());
            staff.setClearImage(false);
        }

        int affectedRows = staffMapper.updateStaff(staff);

        if (Boolean.TRUE.equals(staff.getClearImage())
                || (staff.getImageId() != null && !staff.getImageId().equals(oldImageId))) {
            imageService.deleteImageIfExists(oldImageId);
        }
        log.info("[{}]>>> Updated staff with id: {}, affected rows: {}", TraceUtil.getRequestId(), id, affectedRows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeStaff(Long id) {
        Staff staff = getStaffOrThrow(id);

        if (BaseStatus.FRZU.equals(staff.getStatus())) {
            throw new BusinessException(MgmtErrorCode.STAFF_ALREADY_FROZEN);
        }
        if (!BaseStatus.ACTV.equals(staff.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        staff.setStatus(BaseStatus.FRZU);
        staff.setUpdatedBy(AuthUtils.getUserId());
        staffMapper.updateStaff(staff);
        log.warn("[{}]>>> Staff {} frozen successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreStaff(Long id) {
        Staff staff = getStaffOrThrow(id);

        if (BaseStatus.ACTV.equals(staff.getStatus())) {
            throw new BusinessException(MgmtErrorCode.STAFF_ALREADY_ACTIVE);
        }
        if (!BaseStatus.FRZU.equals(staff.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        staff.setStatus(BaseStatus.ACTV);
        staff.setUpdatedBy(AuthUtils.getUserId());
        staffMapper.updateStaff(staff);
        log.warn("[{}]>>> Staff {} restored successfully<<<", TraceUtil.getRequestId(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStaff(Long id) {
        Staff staff = getStaffOrThrow(id);

        if (BaseStatus.DLTD.equals(staff.getStatus())) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        staff.setStatus(BaseStatus.DLTD);
        staff.setClearImage(true);
        staff.setUpdatedBy(AuthUtils.getUserId());
        staffMapper.updateStaff(staff);

        imageService.deleteImageIfExists(staff.getImageId());
        log.warn("[{}]>>> Staff {} deleted, image cleaned<<<", TraceUtil.getRequestId(), id);
    }

    private Staff getStaffOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        Staff staff = staffMapper.findByDynamicStaff(params);
        if (staff == null) {
            throw new BusinessException(MgmtErrorCode.STAFF_NOT_FOUND);
        }
        return staff;
    }
}
