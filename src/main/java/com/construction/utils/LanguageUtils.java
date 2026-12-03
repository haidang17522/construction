package com.construction.utils;

import com.construction.constant.AppConstants;
import com.construction.dto.common.TraceDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.Optional;


public class LanguageUtils {

    /**
     * Extracts the language code from the custom Trace information within an HTTP request.
     * Defaults to Vietnamese if no trace information is found.
     *
     * @param request The current {@link HttpServletRequest}.
     * @return The language code (e.g., "vi", "en").
     */
    public static String getLanguage(HttpServletRequest request) {
        TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);

        return Optional.of(traceInfo)
                .map(TraceDTO::getLanguage)
                .orElse(AppConstants.VI_LOCALE);
    }

    /**
     * Retrieves the current language code from Spring's {@link LocaleContextHolder}.
     * Normalizes standard ISO language codes to application-specific constants.
     *
     * @return Normalized language code (e.g., "vi-VN", "en-US").
     */
    public static String getLanguage() {
        Locale locale = LocaleContextHolder.getLocale();
        String language = locale.getLanguage();

        // normalize language
        if ("vi".equalsIgnoreCase(language)) {
            return AppConstants.VI_LOCALE;
        }
        if ("en".equalsIgnoreCase(language)) {
            return AppConstants.EN_LOCALE;
        }

        return language;
    }

    /**
     * Checks if the current localized context is set to Vietnamese.
     *
     * @return true if the language is Vietnamese; false otherwise.
     */
    public static boolean isVieLanguage() {
        Locale locale = LocaleContextHolder.getLocale();
        return AppConstants.VI_LOCALE.equalsIgnoreCase(locale.getLanguage()) || "vi".equalsIgnoreCase(
                locale.getLanguage());
    }

    /**
     * Checks if the current localized context is set to English.
     *
     * @return true if the language is English; false otherwise.
     */
    public static boolean isEngLanguage() {
        Locale locale = LocaleContextHolder.getLocale();
        return AppConstants.EN_LOCALE.equalsIgnoreCase(locale.getLanguage()) || "en".equalsIgnoreCase(
                locale.getLanguage());
    }

    /**
     * Selects the appropriate name string based on the current active language.
     * Logic: Returns Vietnamese if active, English if active, otherwise defaults to Lao.
     *
     * @param nameVi   The name in Vietnamese.
     * @param nameEn   The name in English.
     * @param nameLaos The name in Lao.
     * @return The string matching the current user's language preference.
     */
    public static String getNameByLanguage(String nameVi, String nameEn, String nameLaos) {
        if (isVieLanguage()) {
            return nameVi;
        }
        return isEngLanguage() ? nameEn : nameLaos;
    }
}
