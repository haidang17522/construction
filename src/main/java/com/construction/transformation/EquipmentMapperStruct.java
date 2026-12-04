package com.construction.transformation;

import com.construction.dao.model.Equipment;
import com.construction.dto.request.construction.CreateEquipmentRequest;
import com.construction.dto.request.construction.UpdateEquipmentRequest;
import com.construction.dto.response.EquipmentResponse;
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
public interface EquipmentMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "imageIdHashed", source = "imageId", qualifiedByName = "encodeId")
    EquipmentResponse toDTO(Equipment entity);

    List<EquipmentResponse> toDTOList(List<Equipment> entities);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Equipment toEntity(CreateEquipmentRequest dto);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Equipment toEntity(UpdateEquipmentRequest dto);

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
