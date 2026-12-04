package com.construction.transformation;

import com.construction.dao.model.Material;
import com.construction.dto.request.construction.CreateMaterialRequest;
import com.construction.dto.request.construction.UpdateMaterialRequest;
import com.construction.dto.response.MaterialResponse;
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
public interface MaterialMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "imageIdHashed", source = "imageId", qualifiedByName = "encodeId")
    MaterialResponse toDTO(Material entity);

    List<MaterialResponse> toDTOList(List<Material> entities);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Material toEntity(CreateMaterialRequest dto);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Material toEntity(UpdateMaterialRequest dto);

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
