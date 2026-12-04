package com.construction.config.web;

import com.construction.constant.TraceHeader;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String PARAM_IN_HEADER = "header";

    /**
     * Defines the core OpenAPI metadata and security requirements.
     * * @return A customized {@link OpenAPI} instance with JWT and Client Auth support.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        final String bearerAuth = "bearerAuth";
        final String clientId = "Client-Id";
        final String clientSecret = "Client-Secret";

        return new OpenAPI()
                .info(new Info()
                        .title("User Service API")
                        .version("v1")
                        .description("User onboarding APIs"))
                .components(new Components()
                        .addSecuritySchemes(bearerAuth,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement()
                        .addList(bearerAuth)
                        .addList(clientId)
                        .addList(clientSecret));
    }

    /**
     * Adds global HTTP Headers to every API operation listed in Swagger UI.
     * These headers are typically used for logging, tracing, and internationalization.
     *
     * @return An {@link OperationCustomizer} to inject global parameters.
     */
    // 2️⃣ Thêm X-Request-ID và X-Trace-ID cho tất cả các API
    @Bean
    public OperationCustomizer addGlobalHeaders() {
        return (operation, handlerMethod) -> {
            operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                    .in(PARAM_IN_HEADER)
                    .name(TraceHeader.X_REQUEST_ID)
                    .description("Request ID")
                    .example("303992282")
                    .required(false));
            operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                    .in(PARAM_IN_HEADER)
                    .name(TraceHeader.X_TRACE_ID)
                    .example("303992282")
                    .description("Optional trace identifier for correlation")
                    .required(false));
            operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                    .in(PARAM_IN_HEADER)
                    .name(TraceHeader.X_LANGUAGE)
                    .example("vi_VN")
                    .description("Optional trace identifier for correlation")
                    .required(false));
            operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                    .in(PARAM_IN_HEADER)
                    .name(TraceHeader.PSU_DEVICE_OS)
                    .description("PSU device operating system")
                    .example("Android")
                    .required(false));
            operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                    .in(PARAM_IN_HEADER)
                    .name(TraceHeader.PSU_IP_ADDRESS)
                    .description("PSU IP address")
                    .example("192.168.1.100")
                    .required(false));
            operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                    .in(PARAM_IN_HEADER)
                    .name(TraceHeader.PSU_USER_AGENT)
                    .description("PSU user agent")
                    .example("Mozilla/5.0")
                    .required(false));
            return operation;
        };
    }
}
