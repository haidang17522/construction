package com.construction.transformation.common;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring"
)
public interface CommonMapper {
    @Condition
    default boolean isNotEmpty(String value) {
        return value != null;
    }

}
