package com.construction.dto.transformation;

import com.construction.dao.model.Role;
import com.construction.dao.model.User;
import com.construction.dto.request.RelationshipUpdateRoleItem;
import com.construction.dto.request.user.UserCreateRequest;
import com.construction.dto.request.user.UserUpdateRequest;
import com.construction.dto.response.RoleResponse;
import com.construction.dto.response.UserDetailResponse;
import com.construction.dto.response.UserLoginResponse;
import com.construction.dto.response.UserResponse;
import com.construction.utils.HashIdUtil;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(
        componentModel = "spring",
        uses = {CommonMapperStruct.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
@Component
public interface UserMapperStruct {
    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    UserResponse toUserResponse(User user);
    List<UserResponse> toUserResponse(List<User> entities);


    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    RoleResponse toDTO(Role entity);


    @Mapping(target = "roles", source = "roles", qualifiedByName = "rolesToRoleResponses")
    UserLoginResponse toUserLoginResponse(User user);

    @Named("encodeId")
    default String encodeId(Long id) {
        return id != null ? HashIdUtil.encode(id) : null;
    }

    @Named("rolesToRoleResponses")
    default List<RoleResponse> rolesToRoleResponses(List<Role> roles) {
        return roles != null ? roles.stream().map(role -> {
            RoleResponse response = new RoleResponse();
            response.setIdHashed(HashIdUtil.encode(role.getId()));
            response.setCode(HashIdUtil.encode(role.getId()));
            response.setName(role.getName());
            response.setDescription(role.getDescription());
            return response;
        }).collect(Collectors.toList()) : null;
    }

    User toEntity(UserCreateRequest request);

    UserDetailResponse toDetailResponse(User entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateToEntity(UserUpdateRequest request, @MappingTarget User entity);

    @Mapping(target = "id", ignore = true)
    Role toRole(RelationshipUpdateRoleItem item);

    default Role mapRole(String roleId) {
        if (StringUtils.isBlank(roleId)) {
            return null;
        }
        Role role = new Role();
        role.setId(HashIdUtil.decode(roleId));
        return role;
    }
}
