package com.construction.transformation;

import com.construction.dao.model.Image;
import com.construction.dto.request.image.SearchImageRequest;
import com.construction.dto.response.ImageResponse;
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
public interface ImageMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "groupIdHashed", source = "groupId", qualifiedByName = "encodeId")
    ImageResponse toDTO(Image entity);

    List<ImageResponse> toDTOList(List<Image> entities);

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
