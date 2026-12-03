package com.construction.config.security;

import com.construction.constant.ErrorCode;
import com.construction.dto.common.ApiErrorDTO;
import com.construction.dto.common.ErrorResponse;
import com.construction.dto.common.TraceDTO;
import com.construction.utils.TraceUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper objectMapper;

    /**
     * Commences the authentication failure handling by returning a standardized JSON error response.
     *
     * @param request       The incoming {@link HttpServletRequest} that resulted in an AuthenticationException.
     * @param response      The {@link HttpServletResponse} used to send the unauthorized error back to the client.
     * @param authException The exception that was thrown during the authentication process.
     * @throws IOException If an input or output exception occurs while writing the response.
     */
    @Override
    public void commence(@NonNull HttpServletRequest request,
                         @NonNull HttpServletResponse response,
                         @NonNull AuthenticationException authException) throws IOException {

        TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);
        ErrorResponse<ApiErrorDTO> apiResponse = ErrorResponse.errorFromDB(
                traceInfo,
                ErrorCode.ATH_TOKEN_INVALID.getCode(),
                ErrorCode.ATH_TOKEN_INVALID.getMessage(),
                "Authorization"
        );
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}
