package com.construction.transformation;

import com.construction.dao.model.ModulePermissionAction;
import com.construction.dao.model.RoleResource;
import com.construction.dto.response.MenuResponse;
import com.construction.dto.response.permissions.PermissionActionResponse;
import com.construction.utils.LanguageUtils;
import org.mapstruct.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoleResourceMapperStruct {
    @Mapping(source = "id", target = "moduleId")
    @Mapping(source = "name", target = "moduleName")
    @Mapping(source = "parentId", target = "parentId")
    @Mapping(source = "code", target = "code")
    @Mapping(source = "icon", target = "icon", qualifiedByName = "encodeSvgToBase64")
    MenuResponse toMenuResponse(RoleResource resource);

    List<MenuResponse> toMenuResponses(List<RoleResource> resources);

    @AfterMapping
    default void resolveModuleName(RoleResource source,
            @MappingTarget MenuResponse target) {
        target.setModuleName(
                LanguageUtils.getNameByLanguage(
                        source.getName(),
                        source.getNameEn(),
                        source.getName()
                )
        );
    }

    @Named("encodeSvgToBase64")
    default String encodeSvgToBase64(String svg) {
      if (svg == null || svg.isBlank()) {
        return null;
      }

      return Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
    }
    PermissionActionResponse toActionResponse(ModulePermissionAction action);

    @AfterMapping
    default void resolveActionName(ModulePermissionAction source,
                                   @MappingTarget PermissionActionResponse target) {
        target.setActionName(LanguageUtils.getNameByLanguage(
                        source.getName(),
                        source.getNameEn(),
                        source.getName()
                )
        );
    }
}
