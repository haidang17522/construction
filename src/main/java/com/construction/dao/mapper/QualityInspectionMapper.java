package com.construction.dao.mapper;

import com.construction.dao.model.QualityInspection;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface QualityInspectionMapper {
    List<QualityInspection> findDynamicInspections(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicInspections(Map<String, Object> params);

    QualityInspection findByDynamicInspection(Map<String, Object> params);

    int insertInspection(QualityInspection inspection);

    int updateInspection(QualityInspection inspection);
}
