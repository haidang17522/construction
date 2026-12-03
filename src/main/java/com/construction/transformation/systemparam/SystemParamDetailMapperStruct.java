package com.construction.transformation.systemparam;

import com.construction.dao.model.SystemParamDetail;
import com.construction.dto.response.SystemParamDetailInfoResponse;
import com.construction.utils.LanguageUtils;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SystemParamDetailMapperStruct {
    SystemParamDetailInfoResponse toResponse(SystemParamDetail systemParamDetail);

    @AfterMapping
    default void setSystemName(SystemParamDetail source, @MappingTarget SystemParamDetailInfoResponse target) {
        target.setSystemName(LanguageUtils.getNameByLanguage(source.getName(), source.getNameEn(), source.getName()));
    }
}
