package com.construction.controller.staff;

import com.construction.dao.model.Staff;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.staff.CreateStaffRequest;
import com.construction.dto.request.staff.SearchStaffRequest;
import com.construction.dto.request.staff.UpdateStaffRequest;
import com.construction.dto.response.StaffResponse;
import com.construction.service.staff.StaffService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/staffs")
@RequiredArgsConstructor
@Tag(name = "Staff", description = "Quan ly nhan su")
public class StaffController {
    private final StaffService staffService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> doGetStaffs(SearchStaffRequest request) {
        PageResponse<StaffResponse, Staff> response = staffService.findStaffs(request);
        List<StaffResponse> data = response.getList();
        MetaData metaData = response.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{idHash}")
    public ResponseEntity<ApiResponse<StaffResponse>> doGetDetail(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        return ResponseEntity.ok(ApiResponse.success(staffService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> doCreateStaff(@Valid @RequestBody CreateStaffRequest request) {
        staffService.insertStaff(request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> doUpdateStaff(@PathVariable String idHash,
                                                           @Valid @RequestBody UpdateStaffRequest request) {
        Long id = HashIdUtil.decode(idHash);
        staffService.updateStaff(id, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/freeze")
    public ResponseEntity<ApiResponse<Void>> freezeStaff(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        staffService.freezeStaff(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{idHash}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreStaff(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        staffService.restoreStaff(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @DeleteMapping("/{idHash}")
    public ResponseEntity<ApiResponse<Void>> deleteStaff(@PathVariable String idHash) {
        Long id = HashIdUtil.decode(idHash);
        staffService.deleteStaff(id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
