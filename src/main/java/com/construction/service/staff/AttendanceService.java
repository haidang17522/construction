package com.construction.service.staff;

import com.construction.dao.model.StaffAttendance;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.staff.CreateAttendanceRequest;
import com.construction.dto.request.staff.SearchAttendanceRequest;
import com.construction.dto.request.staff.UpdateAttendanceRequest;
import com.construction.dto.response.AttendanceResponse;

public interface AttendanceService {
    PageResponse<AttendanceResponse, StaffAttendance> findAttendances(SearchAttendanceRequest request);

    AttendanceResponse findById(Long id);

    Long createAttendance(Long staffId, CreateAttendanceRequest request);

    void updateAttendance(Long id, UpdateAttendanceRequest request);
}
