package com.construction.dto.transformation;

import com.construction.constant.AppConstants;
import com.construction.utils.MessageUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper(componentModel = "spring")
@Component
public interface CommonMapperStruct {

    default LocalDateTime toLocalDateTime(String value) {
        if (StringUtils.isBlank(value)) return null;
        return LocalDateTime.parse(value, DateTimeFormatter.ofPattern(AppConstants.getDateTimeFormat()));
    }

    default String fromLocalDateTime(LocalDateTime value) {
        if (value == null) return null;
        return value.format(DateTimeFormatter.ofPattern(AppConstants.getDateTimeFormat()));
    }

    @Named("toMessage")
    default String toMessage(String status) {
        return MessageUtils.getMessage("status.code." + status);
    }
}
