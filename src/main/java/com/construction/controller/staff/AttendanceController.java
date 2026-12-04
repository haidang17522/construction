package com.construction.controller.staff;

import com.construction.dao.model.StaffAttendance;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.staff.CreateAttendanceRequest;
import com.construction.dto.request.staff.SearchAttendanceRequest;
import com.construction.dto.request.staff.UpdateAttendanceRequest;
import com.construction.dto.response.AttendanceResponse;
import com.construction.service.staff.AttendanceService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Quan ly cham cong nhan su")
public class AttendanceController {
    private final AttendanceService attendanceService;

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<Object>> doGetAttendances(SearchAttendanceRequest request) {
        PageResponse<AttendanceResponse, StaffAttendance> response =
                attendanceService.findAttendances(request);
        List<AttendanceResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/attendance/{idHash}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.findById(id)));
    }

    @GetMapping("/staffs/{staffIdHash}/attendance")
    public ResponseEntity<ApiResponse<Object>> doGetStaffAttendance(
            @PathVariable String staffIdHash, SearchAttendanceRequest request) {
        Long staffId = HashIdUtil.decode(staffIdHash);
        request.setStaffId(staffId);
        PageResponse<AttendanceResponse, StaffAttendance> response =
                attendanceService.findAttendances(request);
        List<AttendanceResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @PostMapping("/staffs/{staffIdHash}/attendance")
    public ResponseEntity<ApiResponse<Void>> doCreateAttendance(
            @PathVariable String staffIdHash,
            @Valid @RequestBody CreateAttendanceRequest request) {
        Long staffId = HashIdUtil.decode(staffIdHash);
        attendanceService.createAttendance(staffId, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/attendance/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateAttendance(
            @PathVariable String idHash,
            @Valid @RequestBody UpdateAttendanceRequest request) {
        Long id = HashIdUtil.decode(idHash);
        attendanceService.updateAttendance(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
