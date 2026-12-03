package com.construction.config.security.filter;

import com.construction.constant.TraceHeader;
import com.construction.dto.common.TraceDTO;
import com.construction.utils.TraceUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


@Component
@Slf4j
@RequiredArgsConstructor
public class TraceRequestFilter extends OncePerRequestFilter {
    private static final int MAX_PAYLOAD_LENGTH = 50 * 1024 * 1024;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);
        MDC.put(TraceHeader.X_TRACE_ID, traceInfo.getTraceId());
        MDC.put(TraceHeader.X_REQUEST_ID, traceInfo.getRequestId());
        MDC.put(TraceHeader.X_LANGUAGE, traceInfo.getLanguage());
        log.info("[{}]>>> TraceRequestFilter processing request: {} {}", TraceUtil.getRequestId(), request.getMethod(), request.getRequestURI());

        String contentType = request.getContentType();
        if (contentType != null && (contentType.contains("application/json")
                || contentType.contains("application/xml")
                || contentType.contains("text/plain"))) {
            traceLogRequest(request, response, filterChain);
            return;
        }

        try {
            filterChain.doFilter(request, response);
        } catch (Throwable e) {
            log.error("[{}]>>> Error in TraceRequestFilter: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    private static void traceLogRequest(@NonNull HttpServletRequest request,
                                        @NonNull HttpServletResponse response,
                                        @NonNull FilterChain filterChain) throws IOException, ServletException {
        ContentCachingRequestWrapper req = new ContentCachingRequestWrapper(request, MAX_PAYLOAD_LENGTH);
        ContentCachingResponseWrapper res = new ContentCachingResponseWrapper(response);
        try {
            filterChain.doFilter(req, res);
        } catch (Throwable e) {
            log.error("[{}]>>> Error in ClientFilter: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw e;
        } finally {
            try {
                if (!request.getRequestURI().endsWith("contracts")) {
                    String requestBody = new String(req.getContentAsByteArray(), StandardCharsets.UTF_8);
                    String responseBody = new String(res.getContentAsByteArray(), StandardCharsets.UTF_8);
                    Map<String, String> headers = new HashMap<>();
                    request.getHeaderNames().asIterator()
                            .forEachRemaining(headerName -> headers.put(headerName, request.getHeader(headerName)));
                    log.info("[{}]>>> TraceRequestFilter Headers: {}", TraceUtil.getRequestId(), headers);
                    log.info("[{}]>>> TraceRequestFilter Request: {}", TraceUtil.getRequestId(), requestBody);
                    log.info("[{}]>>> TraceRequestFilter Response: {}", TraceUtil.getRequestId(), responseBody);
                }
                res.copyBodyToResponse();
            } catch (Exception e) {
                log.warn("[{}]>>> Failed to log request/response body: {}", TraceUtil.getRequestId(), e.getMessage());
            }
            MDC.clear();
        }
    }

}
