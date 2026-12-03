package com.construction.utils;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public class CurrencyUtils {
    public static final String COMMA_FORMAT = "#,###,###";

    public static String formatCurrency(BigDecimal value) {
        if (value == null) {
            return null;
        }
        DecimalFormat decimalFormat = new DecimalFormat(COMMA_FORMAT);
        return decimalFormat.format(value);
    }

    public static String replaceComma(String s) {
        if (StringUtils.isNotEmpty(s) && s.contains(",")) {
            return s.replace(",", "").trim();
        }
        return s;
    }
}
