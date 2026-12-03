package com.construction.config.converter;

import com.construction.utils.CurrencyUtils;
import com.construction.utils.NumberUtils;
import org.modelmapper.Converter;
import org.modelmapper.spi.MappingContext;

import java.math.BigDecimal;


public class StringToBigDecimalConverter implements Converter<String, BigDecimal> {

    @Override
    public BigDecimal convert(MappingContext<String, BigDecimal> mappingContext) {
        String source = CurrencyUtils.replaceComma(mappingContext.getSource());
        return NumberUtils.tryParseBigDecimal(source);
    }
}
