package com.construction.config.web;

import com.construction.constant.ApiErrorExamples;
import com.construction.constant.ErrorCode;
import com.construction.dao.model.ErrorDefinition;
import com.construction.service.error.ErrorDefinitionService;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

@Configuration
@Slf4j
public class SwaggerExampleCustomizer {

    private final LinkedHashSet<String> ERROR_CODE_COMMON_LIST = new LinkedHashSet<>(
            List.of("CMN_EXPIRED_TOKEN", "CMN_UNVERIFIED_TOKEN", "CMN_INVALID_CREDENTIALS",
                    "CMN_FORBIDDEN", "CMN_WRONG_METHOD", "CMN_INTERNAL_ERROR"));

    private final ErrorDefinitionService errorDefinitionService;
    private final RequestMappingHandlerMapping handlerMapping;

    /**
     * Constructor for dependency injection.
     *
     * @param errorDefinitionService Service to fetch error metadata from DB.
     * @param handlerMapping         Mapping to identify API controller methods.
     */
    public SwaggerExampleCustomizer(ErrorDefinitionService errorDefinitionService,
                                    @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping) {
        this.errorDefinitionService = errorDefinitionService;
        this.handlerMapping = handlerMapping;
    }

    /**
     * Bean to customize the generated OpenAPI specification.
     * Processes each path and adds multiple error examples to the responses section.
     *
     * @return An {@link OpenApiCustomizer} instance.
     */
    @Bean
    public OpenApiCustomizer customErrorExamples() {
        log.info("Initializing Swagger Example Customizer to load error examples from database...");
        return openApi -> {

            // Load all errors from DB once
            Map<String, ErrorDefinition> errorDefinitionMap = this.loadErrorDefinitionsFromDatabase();

            // Build mapping: operationId -> error codes
            Map<String, Set<String>> operationErrorCodes = this.buildOperationErrorCodeMapping();

            // Iterate all operations (each API)
            openApi.getPaths()
                    .forEach((path, pathItem) -> pathItem.readOperations().forEach(operation -> {
                        String operationId = operation.getOperationId();

                        // Get error codes specific to this operation
                        Set<String> errorCodes = operationErrorCodes.get(operationId);

                        // kết hợp tất cả error code trong 1 API: COMMON + Business
                        LinkedHashSet<String> errorCodesCombined =
                                new LinkedHashSet<>(ERROR_CODE_COMMON_LIST); // đặt trước
                        if (errorCodes != null) {
                            errorCodesCombined.addAll(errorCodes); // đặt sau
                        }

                        ApiResponses responses = operation.getResponses();

                        if (operationId.equalsIgnoreCase("verify")) {
                            log.info("aaaa");
                        }

                        // Only add examples for declared error codes
                        errorCodesCombined.forEach(code -> {
                            ErrorDefinition errorDef = errorDefinitionMap.get(code);
                            HttpStatus httpStatusCode = ErrorCode.fromMessage(code).getHttpStatus();

                            if (errorDef == null || errorDef.getExampleResponse() == null) {
                                log.warn(
                                        "operationId = '{}' with Error code '{}' not found in database or has no example response",
                                        operationId, code);
                                return;
                            }

                            Example example = new Example().summary(code).description("Business error: " + code)
                                    .value(errorDef.getExampleResponse());

                            MediaType mediaType = new MediaType().addExamples(code, example);

                            Content content = new Content().addMediaType("application/json", mediaType);

                            ApiResponse apiResponse = new ApiResponse().description(
                                    "Error response for status " + httpStatusCode.value()).content(content);

                            responses.addApiResponse(code, apiResponse);
                        });
                    }));
        };
    }

    /**
     * Load all error definitions from database and map by error code.
     */
    private Map<String, ErrorDefinition> loadErrorDefinitionsFromDatabase() {
        log.info("Loading error definitions from database...");
        List<ErrorDefinition> defs = errorDefinitionService.getAllErrorDefinitions();

        return defs.stream().collect(Collectors.toMap(ErrorDefinition::getErrorCode, def -> def,
                (existing, replacement) -> existing));
    }

    /**
     * Build mapping between operation ID and error codes from @ApiErrorExamples annotation.
     */
    private Map<String, Set<String>> buildOperationErrorCodeMapping() {
        log.info("Building operation to error code mapping...");
        Map<String, Set<String>> mapping = new LinkedHashMap<>();

        Map<RequestMappingInfo, HandlerMethod> handlerMethods = handlerMapping.getHandlerMethods();

        handlerMethods.forEach((requestMapping, handlerMethod) -> {
            Method method = handlerMethod.getMethod();
            ApiErrorExamples annotation = method.getAnnotation(ApiErrorExamples.class);

            if (annotation != null && annotation.value().length > 0) {
                // Generate operation ID (similar to how Swagger generates it)
                String operationId = generateOperationId(method);
                Set<String> errorCodes =
                        Arrays.stream(annotation.value()).collect(Collectors.toCollection(LinkedHashSet::new));

                mapping.put(operationId, errorCodes);
                log.info("Mapped operation '{}' to error codes: {}", operationId, errorCodes);
            }
        });

        return mapping;
    }

    /**
     * Generate operation ID similar to Swagger's default behavior. Format: methodName (e.g.,
     * "verify", "createUser")
     */
    private String generateOperationId(Method method) {
        return method.getName();
    }
}
