package com.construction.dto.transformation;

import com.construction.constant.AppConstants;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper(componentModel = "spring")
@Component
public interface DateTimeMapperStruct {

    default LocalDateTime toLocalDateTime(String value) {
        if (StringUtils.isBlank(value)) return null;
        return LocalDateTime.parse(value, DateTimeFormatter.ofPattern(AppConstants.getDateTimeFormat()));
    }

    default String fromLocalDateTime(LocalDateTime value) {
        if (value == null) return null;
        return value.format(DateTimeFormatter.ofPattern(AppConstants.getDateTimeFormat()));
    }
}
