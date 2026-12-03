package com.construction.config.security.filter;

import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.TraceDTO;
import com.construction.utils.TraceUtil;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;


@Slf4j
@Component
@RestControllerAdvice
public class TraceResponseBodyFilter implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(@NonNull MethodParameter returnType,
                            @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
        // MappingJackson2HttpMessageConverter is deprecated
        return JacksonJsonHttpMessageConverter.class.isAssignableFrom(converterType);
    }

    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body,
                                            @NonNull MethodParameter returnType,
                                            @NonNull MediaType selectedContentType,
                                            @NonNull Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                            @NonNull ServerHttpRequest request,
                                            @NonNull ServerHttpResponse response) {
        try {
            if (!(body instanceof ApiResponse<?> apiResponse)) {
                return body;
            }

            if (apiResponse.getTraceInfo() == null) {
                TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);
                apiResponse.setTraceInfo(traceInfo);
            }
            return apiResponse;
        } catch (Exception e) {
            log.error(">>> Error in ResponseFilter: {}", e.getMessage(), e);
            return body;
        }
    }
}
