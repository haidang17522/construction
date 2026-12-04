package com.construction.dao.mapper;

import com.construction.dao.model.Construction;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ConstructionMapper {
    List<Construction> findDynamicConstructions(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicConstructions(Map<String, Object> params);

    Construction findByDynamicConstruction(Map<String, Object> params);

    int insertConstruction(Construction construction);

    int updateConstruction(Construction construction);
}
