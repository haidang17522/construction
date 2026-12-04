package com.construction.transformation;

import com.construction.dao.model.ConstructionProgress;
import com.construction.dto.request.construction.CreateProgressRequest;
import com.construction.dto.request.construction.UpdateProgressRequest;
import com.construction.dto.response.ProgressResponse;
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
public interface ProgressMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "constructionIdHashed", source = "constructionId", qualifiedByName = "encodeId")
    ProgressResponse toDTO(ConstructionProgress entity);

    List<ProgressResponse> toDTOList(List<ConstructionProgress> entities);

    ConstructionProgress toEntity(CreateProgressRequest dto);

    ConstructionProgress toEntity(UpdateProgressRequest dto);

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
