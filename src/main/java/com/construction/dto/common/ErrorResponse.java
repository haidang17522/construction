package com.construction.dto.common;

import com.construction.constant.ErrorCode;
import com.construction.exception.BaseAppException;
import com.construction.utils.MessageUtils;
import com.construction.utils.ValidationUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

import java.text.MessageFormat;
import java.util.List;

/**
 * Specialized response schema for error cases.
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "ErrorResponse", description = "Standard error response wrapper")
public class ErrorResponse<T> extends ApiResponse<Object> {

    @Schema(description = "Error trace")
    private T error;


    public static ErrorResponse<ApiErrorDTO> error(String code, String messageKey) {
        String message = MessageUtils.getMessage(messageKey);

        ErrorResponse<ApiErrorDTO> response = new ErrorResponse<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    public static ErrorResponse<ApiErrorDTO> error(String code, String messageKey, String target) {
        String message = MessageUtils.getMessage(messageKey);

        ApiErrorDTO errorDTO = new ApiErrorDTO(target, message);
        ErrorResponse<ApiErrorDTO> response = new ErrorResponse<>();
        response.setCode(code);
        response.setError(errorDTO);
        response.setMessage(message);
        return response;
    }

    public static ErrorResponse<ApiErrorDTO> error(TraceDTO traceInfo, String code, String messageKey, String target) {
        ErrorResponse<ApiErrorDTO> response = error(code, messageKey, target);
        response.setTraceInfo(traceInfo);
        return response;
    }

    public static ErrorResponse<ApiErrorDTO> error(BaseAppException ex) {
        String message = MessageUtils.getMessage(ex.getMessageKey());

        ApiErrorDTO errorDTO = new ApiErrorDTO(ex.getTarget(), message);
        ErrorResponse<ApiErrorDTO> response = new ErrorResponse<>();
        response.setError(errorDTO);
        response.setCode(ex.getStatusCode());
        response.setMessage(message);
        return response;
    }

    public static ErrorResponse<ApiErrorDTO> errorFromDB(TraceDTO traceInfo,
                                                         String code,
                                                         String messageKey,
                                                         String target,
                                                         String... messageArgs) {
        ErrorResponse<ApiErrorDTO> response = errorFromDB(code, messageKey, target, messageArgs);
        response.setTraceInfo(traceInfo);
        return response;
    }

    public static ErrorResponse<ApiErrorDTO> errorFromDB(String code,
                                                         String messageKey,
                                                         String target,
                                                         String... messageArgs) {
        String message = MessageUtils.getMessageFromDB(messageKey);

        return buildErrorResponse(code, target, message, messageArgs);
    }

    public static ErrorResponse<ApiErrorDTO> errorFromDB(TraceDTO traceInfo,
                                                         HttpServletRequest request,
                                                         String code,
                                                         String messageKey,
                                                         String target,
                                                         String... messageArgs) {
        String message = MessageUtils.getMessageFromDB(messageKey, request);

        ErrorResponse<ApiErrorDTO> response = buildErrorResponse(code, target, message, messageArgs);
        response.setTraceInfo(traceInfo);

        return response;
    }

    private static ErrorResponse<ApiErrorDTO> buildErrorResponse(String code, String target, String message, String[] messageArgs) {
        message = getFormattedMessage(message, messageArgs);

        ApiErrorDTO errorDTO = new ApiErrorDTO(target, message);

        ErrorResponse<ApiErrorDTO> response = new ErrorResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setError(errorDTO);

        return response;
    }

    public static ErrorResponse<ApiErrorDTO> errorValidationFromDB(String messageTemplate,
                                                                   String target) {
        List<String> messageTemplateParsed = ValidationUtils.parseTemplateMessage(messageTemplate);
        String messageKey = CollectionUtils.isEmpty(messageTemplateParsed) ?
                ErrorCode.CMN_NOT_DEFINE_MESSAGE.getMessage() :
                messageTemplateParsed.get(0);

        String message = MessageUtils.getMessageFromDB(messageKey);

        // replace params
        String finalMessage = message;
        if (!CollectionUtils.isEmpty(messageTemplateParsed) && messageTemplateParsed.size() > 1) {
            // Lấy params từ index 1 trở đi (bỏ messageKey ở index 0)
            List<String> params = messageTemplateParsed.subList(1, messageTemplateParsed.size());
            Object[] paramsArray = params.toArray(new Object[0]);

            finalMessage = MessageUtils.getMessageFormat(message, paramsArray);
        }

        ApiErrorDTO errorDTO = new ApiErrorDTO(target, finalMessage);
        ErrorResponse<ApiErrorDTO> response = new ErrorResponse<>();
        response.setCode(messageKey);
        response.setMessage(finalMessage);
        response.setError(errorDTO);
        return response;
    }

    /**
     * Format message với MessageFormat
     *
     * @param messagePattern pattern từ messages.properties
     * @return formatted message
     */
    public static String getFormattedMessage(String messagePattern, String... messageArgs) {
        if (messageArgs == null || messageArgs.length == 0) {
            return messagePattern;
        }

        return MessageFormat.format(messagePattern, (Object[]) messageArgs);
    }
}
