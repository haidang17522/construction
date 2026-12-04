package com.construction.transformation;

import com.construction.dao.model.QualityInspection;
import com.construction.dto.request.construction.CreateQualityRequest;
import com.construction.dto.request.construction.UpdateQualityRequest;
import com.construction.dto.response.QualityResponse;
import com.construction.dto.transformation.CommonMapperStruct;
import com.construction.utils.HashIdUtil;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {CommonMapperStruct.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface QualityMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "constructionIdHashed", source = "constructionId", qualifiedByName = "encodeId")
    QualityResponse toDTO(QualityInspection entity);

    List<QualityResponse> toDTOList(List<QualityInspection> entities);

    QualityInspection toEntity(CreateQualityRequest dto);

    QualityInspection toEntity(UpdateQualityRequest dto);

    @Named("encodeId")
    default String encodeId(Long id) {
        return id != null ? HashIdUtil.encode(id) : null;
    }

    @Named("decodeId")
    default Long decodeId(String idHashed) {
        return StringUtils.isNotBlank(idHashed)
                ? HashIdUtil.decode(idHashed)
                : null;
    }
}
