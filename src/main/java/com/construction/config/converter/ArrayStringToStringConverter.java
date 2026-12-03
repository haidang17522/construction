package com.construction.config.converter;

import com.construction.utils.ConvertObjectUtils;
import org.modelmapper.Converter;
import org.modelmapper.spi.MappingContext;

import java.util.Map;

public class ArrayStringToStringConverter implements Converter<String[], String> {
    @Override
    public String convert(MappingContext<String[], String> context) {
        String[] source = context.getSource();
        if (source == null) {
            return null;
        }
        String property = context.getMapping().getLastDestinationProperty().getName();
        return ConvertObjectUtils.toJson(Map.of(property, source));
    }
}
