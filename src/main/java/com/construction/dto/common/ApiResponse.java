package com.construction.dto.common;

import com.construction.constant.ApiStatusCodeConstant;
import com.construction.constant.ErrorCode;
import com.construction.utils.LanguageUtils;
import com.construction.utils.MessageUtils;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Response to application")
public class ApiResponse<T> {
    @Schema(description = "Trace information")
    private TraceDTO traceInfo;

    @Schema(description = "Bussiness response code", example = "00")
    private String code;

    @Schema(description = "Error message to customer", example = "Success")
    private String message;

    @Schema(description = "Data or error data")
    private T data;

    @Schema(description = "Meta data")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private MetaData metaData;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> flags = new HashMap<>();


    public static String getMessageSuccess() {
        String language = LanguageUtils.getLanguage();
        return MessageUtils.getMessageFromDB(ErrorCode.SUCCESS.code, language);
    }

    public static <T> ApiResponse<T> success() {
        String message = getMessageSuccess();
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(ApiStatusCodeConstant.SUCCESS);
        response.setMessage(message);
        return response;
    }

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        response.setCode(ApiStatusCodeConstant.SUCCESS);
        response.setMessage("Success");
        return response;
    }

    public static <T> ApiResponse<T> success(T data, MetaData metaData) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        response.setCode(ApiStatusCodeConstant.SUCCESS);
        response.setMessage("Success");
        response.setMetaData(metaData);
        return response;
    }

    public static <T> ApiResponse<T> success(T data, Map<String, Object> flags, MetaData metaData) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        response.setCode(ApiStatusCodeConstant.SUCCESS);
        response.setMessage("Success");
        response.setMetaData(metaData);
        response.setFlags(flags);
        return response;
    }

    public static <T> ApiResponse<T> successFromDB(ErrorCode errorCode, T data) {
        String language = LanguageUtils.getLanguage();
        String message = MessageUtils.getMessageFromDB(errorCode.getMessage(), language);

        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        response.setCode(errorCode.getCode());
        response.setMessage(message);
        return response;
    }

    public static <T> ApiResponse<T> successFromDB(ErrorCode errorCode) {
        String language = LanguageUtils.getLanguage();
        String message = MessageUtils.getMessageFromDB(errorCode.getMessage(), language);

        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(errorCode.getCode());
        response.setMessage(message);
        return response;
    }

    public static <T> ApiResponse<T> successFromDB(ErrorCode errorCode, T data, MetaData metaData) {
        ApiResponse<T> response = successFromDB(errorCode, data);
        response.setMetaData(metaData);
        return response;
    }
}
