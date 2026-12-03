package com.construction.utils;

import java.math.BigDecimal;

public class NumberUtils {

    public static Integer tryParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception ignore) {
            return null;
        }
    }

    public static BigDecimal tryParseBigDecimal(String s) {
        try {
            return new BigDecimal(s);
        } catch (Exception ignore) {
            return null;
        }
    }

    public static Long tryParseLong(String s) {
        try {
            return Long.parseLong(s);
        } catch (Exception ignore) {
            return null;
        }
    }

    public static Double tryParseDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception ignore) {
            return null;
        }
    }

    public static Float tryParseFloat(String s) {
        try {
            return Float.parseFloat(s);
        } catch (Exception ignore) {
            return null;
        }
    }

    /**
     * Convert boolean to Integer for database storage
     *
     * @param value boolean value
     * @return 1 if true, 0 if false
     */
    public static Integer booleanToInteger(boolean value) {
        return value ? 1 : 0;
    }

}
