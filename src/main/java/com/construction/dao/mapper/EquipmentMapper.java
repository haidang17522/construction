package com.construction.dao.mapper;

import com.construction.dao.model.Equipment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface EquipmentMapper {
    List<Equipment> findDynamicEquipments(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicEquipments(Map<String, Object> params);

    Equipment findByDynamicEquipment(Map<String, Object> params);

    int insertEquipment(Equipment equipment);

    int updateEquipment(Equipment equipment);
}
