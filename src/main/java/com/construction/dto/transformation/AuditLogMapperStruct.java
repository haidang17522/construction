package com.construction.dto.transformation;

import com.construction.dao.model.AuditLog;
import org.mapstruct.*;
import org.springframework.stereotype.Component;


@Mapper(
        componentModel = "spring",
        uses = {CommonMapperStruct.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
@Component
public interface AuditLogMapperStruct {
    AuditLog clone(AuditLog entity);
}
