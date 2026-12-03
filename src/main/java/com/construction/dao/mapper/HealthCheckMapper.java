package com.construction.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HealthCheckMapper {
    Long checkDatabase();
}
