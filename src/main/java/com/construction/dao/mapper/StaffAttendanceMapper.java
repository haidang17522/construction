package com.construction.dao.mapper;

import com.construction.dao.model.StaffAttendance;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface StaffAttendanceMapper {
    List<StaffAttendance> findDynamicAttendances(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicAttendances(Map<String, Object> params);

    StaffAttendance findByDynamicAttendance(Map<String, Object> params);

    int insertAttendance(StaffAttendance attendance);

    int updateAttendance(StaffAttendance attendance);
}
