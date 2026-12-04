package com.construction.transformation;

import com.construction.dao.model.ConstructionCost;
import com.construction.dto.request.construction.CreateCostRequest;
import com.construction.dto.request.construction.UpdateCostRequest;
import com.construction.dto.response.CostResponse;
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
public interface CostMapperStruct {

    @Mapping(target = "idHashed", source = "id", qualifiedByName = "encodeId")
    @Mapping(target = "constructionIdHashed", source = "constructionId", qualifiedByName = "encodeId")
    CostResponse toDTO(ConstructionCost entity);

    List<CostResponse> toDTOList(List<ConstructionCost> entities);

    ConstructionCost toEntity(CreateCostRequest dto);

    ConstructionCost toEntity(UpdateCostRequest dto);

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
