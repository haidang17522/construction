package com.construction.dao.mapper;

import com.construction.dao.model.Image;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ImageMapper {
    List<Image> findDynamicImages(Map<String, Object> params);

    Image findByDynamicImage(Map<String, Object> params);

    Long countDynamicImages(Map<String, Object> params);

    int insertImage(Image image);

    int updateImage(Image image);

    int deleteImage(@Param("id") Long id);
}
