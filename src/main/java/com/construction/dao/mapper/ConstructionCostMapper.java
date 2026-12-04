package com.construction.dao.mapper;

import com.construction.dao.model.ConstructionCost;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ConstructionCostMapper {
    List<ConstructionCost> findDynamicCosts(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicCosts(Map<String, Object> params);

    ConstructionCost findByDynamicCost(Map<String, Object> params);

    int insertCost(ConstructionCost cost);

    int updateCost(ConstructionCost cost);
}
