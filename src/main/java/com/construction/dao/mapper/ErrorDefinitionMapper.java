package com.construction.dao.mapper;

import com.construction.dao.model.ErrorDefinition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


@Mapper
public interface ErrorDefinitionMapper {
    List<ErrorDefinition> findAllErrorDefinitions();

    ErrorDefinition findErrorDefinitionByCodeAndLang(@Param("errorCode") String errorCode,
                                                     @Param("language") String language);

    List<ErrorDefinition> getAllErrorDefinitionsByCondition(
            @Param("condition") Map<String, Object> condition);
}
