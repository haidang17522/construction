package com.construction.transformation.systemparam;

import com.construction.dao.model.SystemParam;
import com.construction.dao.model.SystemParamDetail;
import com.construction.dto.request.SystemParamDetailCreateRequest;
import com.construction.dto.request.SystemParamUpdateRequest;
import com.construction.dto.request.SystemParamdetailUpdateRequest;
import com.construction.dto.response.SystemParamDetailResponse;
import com.construction.dto.response.SystemParamResponse;
import com.construction.dto.transformation.CommonMapperStruct;
import org.mapstruct.*;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {CommonMapperStruct.class, SystemParamDetailMapperStruct.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SystemParamMapperStruct {
    SystemParamResponse toResponse(SystemParam systemParam);

    List<SystemParamResponse> toResponses(List<SystemParam> systemParams);

    SystemParamDetailResponse toDetailResponse(SystemParam systemParam);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateToEntity(SystemParamUpdateRequest dto, @MappingTarget SystemParam entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateToParamDetailEntity(SystemParamdetailUpdateRequest dto, @MappingTarget SystemParamDetail entity);

    SystemParamDetail toParamDetailEntity(SystemParamDetailCreateRequest dto);
}
