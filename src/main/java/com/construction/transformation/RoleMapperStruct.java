package com.construction.transformation;

import com.construction.dao.model.Role;
import com.construction.dto.request.role.CreateRoleRequest;
import com.construction.dto.request.role.UpdateRoleRequest;
import com.construction.dto.response.RoleResponse;
import com.construction.dto.transformation.CommonMapperStruct;
import com.construction.utils.HashIdUtil;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;

import java.util.Collections;
import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {CommonMapperStruct.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RoleMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    RoleResponse toDTO(Role entity);

    List<RoleResponse> toDTOList(List<Role> entities);

    Role toEntity(CreateRoleRequest dto);

    Role toEntity(UpdateRoleRequest dto);

    @Mapping(target = "id", source = "idHashed", qualifiedByName = "decodeId")
    Role toEntity(RoleResponse dto);

    List<Role> responseToEntityList(List<RoleResponse> dto);

    List<Role> createRequestToEntityList(List<CreateRoleRequest> dto);

    List<Role> updateRequestToEntityList(List<UpdateRoleRequest> dto);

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

    @Named("roleResponsesToRoles")
    default List<Role> rolesToRoleResponses(List<RoleResponse> roleResponses) {
        if (roleResponses != null) {
            return roleResponses.stream().map(roleResponse -> {
                        Role role = new Role();
                        role.setId(HashIdUtil.decode(roleResponse.getIdHashed()));
                        role.setCode(roleResponse.getCode());
                        role.setName(roleResponse.getName());
                        role.setDescription(roleResponse.getDescription());
                        role.setStatus(roleResponse.getStatus() != null ? roleResponse.getStatus() : null);
                        return role;
                    }
            ).toList();
        }
        return Collections.emptyList();
    }
}
