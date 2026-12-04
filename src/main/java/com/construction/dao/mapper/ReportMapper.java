package com.construction.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper {

    Map<String, Object> selectProgressSummary(Map<String, Object> params);

    List<Map<String, Object>> selectProgressItems(Map<String, Object> params);

    Map<String, Object> selectCostSummary(Map<String, Object> params);

    List<Map<String, Object>> selectCostByType(Map<String, Object> params);

    Map<String, Object> selectEquipmentSummary(Map<String, Object> params);

    List<Map<String, Object>> selectEquipmentItems(Map<String, Object> params);

    Map<String, Object> selectLaborSummary(Map<String, Object> params);

    List<Map<String, Object>> selectLaborItems(Map<String, Object> params);

    Map<String, Object> selectQualitySummary(Map<String, Object> params);

    List<Map<String, Object>> selectQualityItems(Map<String, Object> params);
}
