package com.construction.utils;

import com.construction.constant.AppConstants;
import com.construction.constant.TraceHeader;
import com.construction.dto.common.TraceDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.server.ServerHttpRequest;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Xử lý các trace
 *
 */
@Slf4j
public class TraceUtil {
    private TraceUtil() {
    }

    public static TraceDTO getTraceInfoFromRequest(HttpServletRequest request) {
        TraceDTO traceInfo = (TraceDTO) request.getAttribute("traceInfo");

        if (traceInfo == null) {
            String traceId = Optional.ofNullable(request.getHeader(TraceHeader.X_TRACE_ID)).orElseGet(() -> {
                String newTraceId = UUID.randomUUID().toString();
                log.info(">>> Generated new Trace ID: {}", newTraceId);
                return newTraceId;
            });
            String requestId = Optional.ofNullable(request.getHeader(TraceHeader.X_REQUEST_ID)).orElseGet(() -> {
                String newTraceRequestId = UUID.randomUUID().toString();
                log.info(">>> Generated new Trace Request ID: {}", newTraceRequestId);
                return newTraceRequestId;
            });
            String language = Optional.ofNullable(request.getHeader(TraceHeader.X_LANGUAGE)).orElseGet(() -> {
                String defaultLanguage = AppConstants.VI_LOCALE;
                log.info(">>> Generated default language: {}", defaultLanguage);
                return defaultLanguage;
            });
            traceInfo = new TraceDTO(requestId, language, traceId, LocalDateTime.now());
            request.setAttribute("traceInfo", traceInfo);
        }

        return traceInfo;
    }


    public static TraceDTO getTraceInfoFromRequest(ServerHttpRequest request) {
        String requestId = Optional.ofNullable(request.getHeaders().getFirst(TraceHeader.X_REQUEST_ID))
                .orElse(UUID.randomUUID().toString());
        String traceId = Optional.ofNullable(request.getHeaders().getFirst(TraceHeader.X_TRACE_ID))
                .orElse(UUID.randomUUID().toString());
        String language = Optional.ofNullable(request.getHeaders().getFirst(TraceHeader.X_LANGUAGE))
                .orElse(AppConstants.VI_LOCALE);
        return new TraceDTO(requestId, language, traceId, LocalDateTime.now());
    }

    public static String getRequestId() {
        try {
            return MDC.get(TraceHeader.X_REQUEST_ID);
        } catch (Exception e) {
            log.warn(">>> TraceUtil getRequestId() Failed to get requestId from MDC: {}", e.getMessage());
            return null;
        }
    }
}
