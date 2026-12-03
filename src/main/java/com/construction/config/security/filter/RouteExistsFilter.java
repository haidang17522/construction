package com.construction.config.security.filter;

import com.construction.constant.ErrorCode;
import com.construction.dto.common.ApiErrorDTO;
import com.construction.dto.common.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
public class RouteExistsFilter extends OncePerRequestFilter {

    private static final String TARGET_PATH = "path";

    /** Các path không do RequestMappingHandlerMapping quản lý -> bỏ qua kiểm tra route. */
    private static final List<String> SKIP_PATH_PREFIXES = List.of(
            "/actuator",
            "/error",
            "/swagger-ui",
            "/v3/api-docs",
            "/docs"
    );

    private final ObjectMapper objectMapper;
    private final ObjectProvider<RequestMappingHandlerMapping> handlerMappingProvider;

    public RouteExistsFilter(ObjectMapper objectMapper,
                             @Qualifier("requestMappingHandlerMapping")
                             ObjectProvider<RequestMappingHandlerMapping> handlerMappingProvider) {
        this.objectMapper = objectMapper;
        this.handlerMappingProvider = handlerMappingProvider;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return SKIP_PATH_PREFIXES.stream()
                .anyMatch(prefix -> path.equals(prefix) || path.startsWith(prefix + "/"));
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        if (routeExists(request)) {
            chain.doFilter(request, response);
            return;
        }
        writeNotFound(request, response);
    }

    private boolean routeExists(HttpServletRequest request) {
        RequestMappingHandlerMapping handlerMapping = handlerMappingProvider.getIfAvailable();
        if (handlerMapping == null) {
            return true;   // fail open
        }

        if (ServletRequestPathUtils.hasParsedRequestPath(request)) {
            return hasHandler(handlerMapping, request);
        }

        ServletRequestPathUtils.parseAndCache(request);
        try {
            return hasHandler(handlerMapping, request);
        } finally {
            ServletRequestPathUtils.clearParsedRequestPath(request);
        }
    }

    private boolean hasHandler(RequestMappingHandlerMapping handlerMapping,
                               HttpServletRequest request) {
        try {
            return handlerMapping.getHandler(request) != null;
        } catch (Exception ex) {
            // 405, 415, ... => path vẫn tồn tại, để luồng bình thường xử lý
            log.debug("Handler lookup raised {} for {} -> treat as existing route",
                    ex.getClass().getSimpleName(), request.getMethod());
            return true;
        }
    }

    private void writeNotFound(HttpServletRequest request,
                               HttpServletResponse response) throws IOException {
        ErrorCode errorCode = ErrorCode.CMN_API_PATH_NOT_FOUND;

        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");

        ErrorResponse<ApiErrorDTO> body  = ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), TARGET_PATH, request.getRequestURI());

        objectMapper.writeValue(response.getWriter(), body);
    }
}
