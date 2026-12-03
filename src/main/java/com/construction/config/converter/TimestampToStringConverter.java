package com.construction.config.converter;

import com.construction.utils.DateTimeUtil;
import org.modelmapper.Converter;
import org.modelmapper.spi.MappingContext;

import java.sql.Timestamp;

/**
 * @author DUYTQ
 */

public class TimestampToStringConverter implements Converter<Timestamp, String> {

    @Override
    public String convert(MappingContext<Timestamp, String> context) {
        Timestamp timestamp = context.getSource();
        return DateTimeUtil.parseString(timestamp);
    }
}
