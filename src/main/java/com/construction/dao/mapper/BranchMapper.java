package com.construction.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BranchMapper {
    Long countById(@Param("id") Long id);

    String findNameById(@Param("id") Long id);
}
