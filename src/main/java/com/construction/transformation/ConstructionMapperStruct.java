package com.construction.transformation;

import com.construction.dao.model.Construction;
import com.construction.dto.request.construction.CreateConstructionRequest;
import com.construction.dto.request.construction.UpdateConstructionRequest;
import com.construction.dto.response.ConstructionResponse;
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
public interface ConstructionMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "imageIdHashed", source = "imageId", qualifiedByName = "encodeId")
    ConstructionResponse toDTO(Construction entity);

    List<ConstructionResponse> toDTOList(List<Construction> entities);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Construction toEntity(CreateConstructionRequest dto);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Construction toEntity(UpdateConstructionRequest dto);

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
