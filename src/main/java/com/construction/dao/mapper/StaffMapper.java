package com.construction.dao.mapper;

import com.construction.dao.model.Staff;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface StaffMapper {
    List<Staff> findDynamicStaffs(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicStaffs(Map<String, Object> params);

    Staff findByDynamicStaff(Map<String, Object> params);

    int insertStaff(Staff staff);

    int updateStaff(Staff staff);
}
