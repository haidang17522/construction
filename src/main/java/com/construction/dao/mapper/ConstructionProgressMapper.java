package com.construction.dao.mapper;

import com.construction.dao.model.ConstructionProgress;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ConstructionProgressMapper {
    List<ConstructionProgress> findDynamicProgresses(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicProgresses(Map<String, Object> params);

    ConstructionProgress findByDynamicProgress(Map<String, Object> params);

    int insertProgress(ConstructionProgress progress);

    int updateProgress(ConstructionProgress progress);
}
