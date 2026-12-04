package com.construction.dao.mapper;

import com.construction.dao.model.Material;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface MaterialMapper {
    List<Material> findDynamicMaterials(Map<String, Object> params);

    Integer findRowNumberOfId(Map<String, Object> params);

    Long countDynamicMaterials(Map<String, Object> params);

    Material findByDynamicMaterial(Map<String, Object> params);

    int insertMaterial(Material material);

    int updateMaterial(Material material);
}
