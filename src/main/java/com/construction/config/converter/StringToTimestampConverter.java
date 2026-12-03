package com.construction.config.converter;

import com.construction.utils.DateTimeUtil;
import org.modelmapper.Converter;
import org.modelmapper.spi.MappingContext;

import java.sql.Timestamp;

/**
 * @author DUYTQ
 */

public class StringToTimestampConverter implements Converter<String, Timestamp> {
    @Override
    public Timestamp convert(MappingContext<String, Timestamp> mappingContext) {
        String source = mappingContext.getSource();
        return DateTimeUtil.parseTimestamp(source);
    }
}
