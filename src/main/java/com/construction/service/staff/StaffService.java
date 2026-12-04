package com.construction.service.staff;

import com.construction.dao.model.Staff;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.staff.CreateStaffRequest;
import com.construction.dto.request.staff.SearchStaffRequest;
import com.construction.dto.request.staff.UpdateStaffRequest;
import com.construction.dto.response.StaffResponse;

import java.util.List;

public interface StaffService {
    PageResponse<StaffResponse, Staff> findStaffs(SearchStaffRequest request);

    StaffResponse findById(Long id);

    Long insertStaff(CreateStaffRequest request);

    void updateStaff(Long id, UpdateStaffRequest request);

    void freezeStaff(Long id);

    void restoreStaff(Long id);

    void deleteStaff(Long id);
}
