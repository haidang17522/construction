package com.construction.utils;

import java.util.regex.Pattern;

public class TextValidationUtils {
    // Regex chỉ cho phép chữ cái Latin (a-z, A-Z) và số (0-9)
    private static final Pattern ALPHANUMERIC_PATTERN =
            Pattern.compile("^[a-zA-Z0-9]+$");

    // Regex chỉ cho phép chữ cái Latin (không số)
    private static final Pattern ALPHA_PATTERN =
            Pattern.compile("^[a-zA-Z]+$");

    // Regex chỉ cho phép số
    private static final Pattern NUMERIC_PATTERN =
            Pattern.compile("^\\d+$");

    // Không cho phép khởi tạo (utility class)
    private TextValidationUtils() {
    }

    /**
     * Kiểm tra chuỗi chỉ bao gồm chữ cái Latin (a-z, A-Z) và số (0-9).
     * Ví dụ: "abc123" -> true, "abc 123" -> false, "" -> false.
     */
    public static boolean isAlphanumeric(String str) {
        return str != null && !str.isEmpty()
                && ALPHANUMERIC_PATTERN.matcher(str).matches();
    }

    /**
     * Kiểm tra chuỗi chỉ bao gồm chữ cái (không chứa số).
     */
    public static boolean isAlpha(String str) {
        return str != null && !str.isEmpty()
                && ALPHA_PATTERN.matcher(str).matches();
    }

    /**
     * Kiểm tra chuỗi chỉ bao gồm chữ số.
     */
    public static boolean isNumeric(String str) {
        return str != null && !str.isEmpty()
                && NUMERIC_PATTERN.matcher(str).matches();
    }

    /**
     * Kiểm tra chuỗi có null hoặc rỗng (sau khi trim) hay không.
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Kiểm tra chuỗi chỉ gồm chữ và số, dùng duyệt ký tự thay vì Regex
     * (tối ưu hơn khi gọi nhiều lần trong vòng lặp lớn).
     */
    public static boolean isAlphanumericFast(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isLetterOrDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
