package com.construction.utils;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
public class ValidationUtils {

    public static final String DELIMITER_PARAM = "||";

    private static final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    /**
     * Constructs a localized error template string including parameters.
     * Logic:
     * 1. Detects current user language.
     * 2. Translates the field name using i18n bundles.
     * 3. Compiles the message key, translated field name, and arguments into a template.
     *
     * @param message   The core error message key (e.g., ErrorCode.REQUIRED).
     * @param fieldName The logical name of the field (to be translated).
     * @param args      Optional additional arguments (e.g., limit values, current values).
     * @return A formatted template string: MESSAGE||FIELD_NAME||ARG1||ARG2...
     */
    public static String getMessageTemplateWithParams(String message, String fieldName,
                                                      String... args) {
        // Get language
        String language = LanguageUtils.getLanguage();

        // get fieldName from i18N
        String fieldNameFromI18N = MessageUtils.getMessage(fieldName, language);

        return ValidationUtils.buildTemplateMessage(message, fieldNameFromI18N, args);
    }

    /**
     * Concatenates raw message components using the defined delimiter.
     *
     * @param messageKey The main error identifier.
     * @param fieldName  The resolved field name.
     * @param args       Additional context parameters.
     * @return A delimited string.
     */
    public static String buildTemplateMessage(String messageKey, String fieldName, String... args) {
        StringBuilder messageTemplateWithParams = new StringBuilder(messageKey);

        if (fieldName != null) {
            messageTemplateWithParams.append(DELIMITER_PARAM).append(fieldName);
        }

        // Thêm các args vào
        if (args != null) {
            for (String arg : args) {
                messageTemplateWithParams.append(DELIMITER_PARAM).append(arg);
            }
        }

        return messageTemplateWithParams.toString();
    }

    /**
     * Reverses the template construction by splitting a delimited string into its components.
     * Useful for the API Gateway or Frontend to interpret error details.
     *
     * @param templateMessage The delimited string to parse.
     * @return A {@link List} of strings containing the message key followed by parameters.
     */
    public static List<String> parseTemplateMessage(String templateMessage) {
        if (templateMessage == null || templateMessage.isEmpty()) {
            return new ArrayList<>();
        }

        String[] parts = templateMessage.split(Pattern.quote(DELIMITER_PARAM));
        return Arrays.asList(parts);
    }

}


