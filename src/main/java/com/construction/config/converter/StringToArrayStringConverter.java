package com.construction.config.converter;

import com.construction.utils.ConvertObjectUtils;
import org.modelmapper.Converter;
import org.modelmapper.spi.MappingContext;

public class StringToArrayStringConverter implements Converter<String, String[]> {

    @Override
    public String[] convert(MappingContext<String, String[]> context) {
        String source = context.getSource();
        String property = context.getMapping().getLastDestinationProperty().getName();
        return ConvertObjectUtils.getArrayFromJson(source, property, String[].class);
    }
}
