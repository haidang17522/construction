package com.construction.dto.transformation;

import com.construction.dao.model.UserAuthProvider;
import com.construction.dto.request.user.CreateUserProviderRequest;
import com.construction.dto.request.user.UpdateUserProviderRequest;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {CommonMapperStruct.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
@Component
public interface UserAuthProviderMapperStruct {
    UserAuthProvider toEntity(CreateUserProviderRequest request);
    List<UserAuthProvider> toEntity(List<CreateUserProviderRequest> request);

    List<CreateUserProviderRequest> toCreateRequest(List<UpdateUserProviderRequest> providers);
}
