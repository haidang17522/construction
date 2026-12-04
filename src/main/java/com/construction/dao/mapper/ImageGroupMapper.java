package com.construction.dao.mapper;

import com.construction.dao.model.ImageGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ImageGroupMapper {
    List<ImageGroup> findDynamicImageGroups(Map<String, Object> params);

    ImageGroup findByDynamicImageGroup(Map<String, Object> params);

    Long countDynamicImageGroups(Map<String, Object> params);

    int insertImageGroup(ImageGroup imageGroup);

    int updateImageGroup(ImageGroup imageGroup);

    int deleteImageGroup(@Param("id") Long id);
}
