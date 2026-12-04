package com.construction.transformation;

import com.construction.dao.model.ImageGroup;
import com.construction.dto.request.image.CreateImageGroupRequest;
import com.construction.dto.request.image.UpdateImageGroupRequest;
import com.construction.dto.response.ImageGroupResponse;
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
public interface ImageGroupMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    ImageGroupResponse toDTO(ImageGroup entity);

    List<ImageGroupResponse> toDTOList(List<ImageGroup> entities);

    ImageGroup toEntity(CreateImageGroupRequest dto);

    ImageGroup toEntity(UpdateImageGroupRequest dto);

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
