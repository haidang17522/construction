package com.construction.utils;

import com.construction.constant.AppConstants;
import com.construction.constant.TraceHeader;
import com.construction.dao.model.ErrorDefinition;
import com.construction.service.error.ErrorDefinitionService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;


@Component
public class MessageUtils {
    private static MessageSource messageSource;
    private static ErrorDefinitionService errorDefinitionService;

    public MessageUtils(MessageSource messageSource, ErrorDefinitionService errorDefinitionService) {
        MessageUtils.messageSource = messageSource;
        MessageUtils.errorDefinitionService = errorDefinitionService;
    }

    public static String getMessage(MessageSource messageSource, String key, Locale locale) {
        return messageSource.getMessage(key, null, locale);
    }

    public static String getMessage(String key, String language) {
        try {
            language = isValidLocale(language) ? language : AppConstants.DEFAULT_LOCALE;
            Locale locale = Locale.forLanguageTag(language.replace("_", "-"));
            return messageSource.getMessage(key, null, locale);
        } catch (Exception e) {
            return key;
        }
    }

    public static String getMessage(String key) {
        try {
            return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
        } catch (Exception e) {
            return key;
        }
    }

    public static String getMessageFromDB(String key, String language) {
        String lang = isValidLocale(language) ? language : AppConstants.DEFAULT_LOCALE;
        ErrorDefinition errorDefinition = errorDefinitionService.getErrorDefinition(key, lang);
        if (errorDefinition == null || StringUtils.isBlank(errorDefinition.getErrorMessage())) {
            return key;
        }
        return errorDefinition.getErrorMessage();
    }

    public static String getMessageFromDB(String key) {
        Locale locale = LocaleContextHolder.getLocale();
        String language = locale.getLanguage() + "_" + locale.getCountry();
        language = isValidLocale(language) ? language : AppConstants.DEFAULT_LOCALE;
        return getMessageFromDB(key, language);
    }

    public static String getMessageFromDB(String key, HttpServletRequest request) {
        String language = Optional.ofNullable(request.getHeader(TraceHeader.X_LANGUAGE)).orElse(AppConstants.DEFAULT_LOCALE);
        language = isValidLocale(language) ? language : AppConstants.DEFAULT_LOCALE;
        return getMessageFromDB(key, language);
    }


    public static String getMessageFormat(String message, Object... args) {
        try {
            return MessageFormat.format(message, args);
        } catch (Exception e) {
            return message;
        }
    }

    public static String getMessage(String key, Object... args) {
        String message = messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
        return MessageFormat.format(message, args);
    }

    public static String encodeBase64Utf8(String input) {
        if (input == null) {
            return null;
        }
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    public static boolean isValidLocale(String locale) {
        if (locale == null || locale.isBlank()) {
            return false;
        }
        return locale.matches("^[a-z]{2}_[A-Z]{2}$");
    }
}
