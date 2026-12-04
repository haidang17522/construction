package com.construction.service.staff.impl;

import com.construction.constant.ErrorCode;
import com.construction.constant.MgmtErrorCode;
import com.construction.dao.mapper.StaffAttendanceMapper;
import com.construction.dao.mapper.StaffMapper;
import com.construction.dao.model.Staff;
import com.construction.dao.model.StaffAttendance;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.staff.CreateAttendanceRequest;
import com.construction.dto.request.staff.SearchAttendanceRequest;
import com.construction.dto.request.staff.UpdateAttendanceRequest;
import com.construction.dto.response.AttendanceResponse;
import com.construction.exception.BusinessException;
import com.construction.service.staff.AttendanceService;
import com.construction.transformation.AttendanceMapperStruct;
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
public class AttendanceServiceImpl implements AttendanceService {
    private final StaffAttendanceMapper attendanceMapper;
    private final StaffMapper staffMapper;
    private final AttendanceMapperStruct attendanceMapperStruct;
    private final PagingDelegate pagingDelegate;

    private static final String DEFAULT_ORDER_BY = "WORK_DATE DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("workDate", "WORK_DATE"),
            Map.entry("status", "STATUS"),
            Map.entry("createdAt", "CREATED_AT"),
            Map.entry("updatedAt", "UPDATED_AT")
    );

    @Override
    public PageResponse<AttendanceResponse, StaffAttendance> findAttendances(SearchAttendanceRequest request) {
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
                Integer rn = attendanceMapper.findRowNumberOfId(focusParams);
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

            List<StaffAttendance> attendances = attendanceMapper.findDynamicAttendances(params);

            if (CollectionUtils.isEmpty(attendances)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<StaffAttendance> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(attendances);
            }

            List<AttendanceResponse> responseList = attendanceMapperStruct.toDTOList(attendances);
            enrichWithStaffInfo(responseList);

            PageResponse<AttendanceResponse, StaffAttendance> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[{}]>>> AttendanceServiceImpl.findAttendances() ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public AttendanceResponse findById(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        List<StaffAttendance> list = attendanceMapper.findDynamicAttendances(map);
        if (!CollectionUtils.isEmpty(list) && list.size() == 1) {
            AttendanceResponse response = attendanceMapperStruct.toDTO(list.get(0));
            enrichWithStaffInfo(List.of(response));
            return response;
        }
        throw new BusinessException(MgmtErrorCode.ATTENDANCE_NOT_FOUND);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAttendance(Long staffId, CreateAttendanceRequest request) {
        Staff staff = getStaffOrThrow(staffId);

        if (request.getWorkDate() == null) {
            request.setWorkDate(LocalDate.now());
        }

        Map<String, Object> check = new HashMap<>();
        check.put("staffId", staffId);
        List<StaffAttendance> existing = attendanceMapper.findDynamicAttendances(check);
        boolean duplicate = existing.stream()
                .anyMatch(a -> request.getWorkDate().equals(a.getWorkDate()));
        if (duplicate) {
            throw new BusinessException(MgmtErrorCode.ATTENDANCE_ALREADY_EXISTS);
        }

        validateCheckTimes(request.getCheckIn(), request.getCheckOut());

        StaffAttendance attendance = attendanceMapperStruct.toEntity(request);
        attendance.setStaffId(staff.getId());
        attendance.setCreatedBy(AuthUtils.getUserId());
        int row = attendanceMapper.insertAttendance(attendance);
        log.info("[{}]>>> Inserted attendance with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), attendance.getId(), row);
        return attendance.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAttendance(Long id, UpdateAttendanceRequest request) {
        StaffAttendance existing = getAttendanceOrThrow(id);
        validateCheckTimes(
                request.getCheckIn() != null ? request.getCheckIn() : existing.getCheckIn(),
                request.getCheckOut() != null ? request.getCheckOut() : existing.getCheckOut()
        );

        StaffAttendance attendance = attendanceMapperStruct.toEntity(request);
        attendance.setId(existing.getId());
        attendance.setUpdatedBy(AuthUtils.getUserId());
        int affectedRows = attendanceMapper.updateAttendance(attendance);
        log.info("[{}]>>> Updated attendance with id: {}, affected rows: {}",
                TraceUtil.getRequestId(), id, affectedRows);
    }

    private void validateCheckTimes(java.time.LocalTime checkIn, java.time.LocalTime checkOut) {
        if (checkIn != null && checkOut != null && checkOut.isBefore(checkIn)) {
            throw new BusinessException(MgmtErrorCode.ATTENDANCE_CHECK_OUT_BEFORE_CHECK_IN);
        }
    }

    private Staff getStaffOrThrow(Long staffId) {
        Map<String, Object> params = Map.of("id", staffId);
        Staff staff = staffMapper.findByDynamicStaff(params);
        if (staff == null) {
            throw new BusinessException(MgmtErrorCode.STAFF_NOT_FOUND);
        }
        return staff;
    }

    private StaffAttendance getAttendanceOrThrow(Long id) {
        Map<String, Object> params = Map.of("id", id);
        StaffAttendance attendance = attendanceMapper.findByDynamicAttendance(params);
        if (attendance == null) {
            throw new BusinessException(MgmtErrorCode.ATTENDANCE_NOT_FOUND);
        }
        return attendance;
    }

    private void enrichWithStaffInfo(List<AttendanceResponse> responses) {
        if (CollectionUtils.isEmpty(responses)) {
            return;
        }
        responses.forEach(r -> {
            if (StringUtils.isNotBlank(r.getStaffIdHashed())) {
                Long staffId = HashIdUtil.decode(r.getStaffIdHashed());
                Map<String, Object> params = Map.of("id", staffId);
                Staff staff = staffMapper.findByDynamicStaff(params);
                if (staff != null) {
                    r.setStaffCode(staff.getCode());
                    r.setStaffName(staff.getFullName());
                }
            }
        });
    }
}
