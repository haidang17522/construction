package com.construction.config.converter;

import com.construction.utils.CurrencyUtils;
import org.modelmapper.Converter;
import org.modelmapper.spi.MappingContext;

import java.math.BigDecimal;

public class BigDecimalToStringConverter implements Converter<BigDecimal, String> {

    @Override
    public String convert(MappingContext<BigDecimal, String> context) {
        return CurrencyUtils.formatCurrency(context.getSource());
    }
}
