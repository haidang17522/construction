package com.construction.transformation;

import com.construction.dao.model.StaffAttendance;
import com.construction.dto.request.staff.CreateAttendanceRequest;
import com.construction.dto.request.staff.UpdateAttendanceRequest;
import com.construction.dto.response.AttendanceResponse;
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
public interface AttendanceMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "staffIdHashed", source = "staffId", qualifiedByName = "encodeId")
    AttendanceResponse toDTO(StaffAttendance entity);

    List<AttendanceResponse> toDTOList(List<StaffAttendance> entities);

    StaffAttendance toEntity(CreateAttendanceRequest dto);

    StaffAttendance toEntity(UpdateAttendanceRequest dto);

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
