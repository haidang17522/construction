package com.construction.transformation;

import com.construction.dao.model.Staff;
import com.construction.dto.request.staff.CreateStaffRequest;
import com.construction.dto.request.staff.UpdateStaffRequest;
import com.construction.dto.response.StaffResponse;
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
public interface StaffMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "imageIdHashed", source = "imageId", qualifiedByName = "encodeId")
    StaffResponse toDTO(Staff entity);

    List<StaffResponse> toDTOList(List<Staff> entities);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Staff toEntity(CreateStaffRequest dto);

    @Mapping(target = "imageId", source = "imageId", qualifiedByName = "decodeId")
    Staff toEntity(UpdateStaffRequest dto);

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
