package com.construction.exception.handler;

import com.construction.constant.ApiStatusCodeConstant;
import com.construction.constant.ErrorCode;
import com.construction.constant.IErrorCode;
import com.construction.dto.common.ApiErrorDTO;
import com.construction.dto.common.ErrorResponse;
import com.construction.exception.BaseAppException;
import com.construction.exception.BusinessException;
import com.construction.exception.FieldValidationException;
import com.construction.utils.MessageUtils;
import com.construction.validation.annotation.FieldNameProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import javax.naming.AuthenticationException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleBusiness(BusinessException ex,
                                                                     HttpServletRequest request) {
        log.info(">>> BUSINESS ERROR: {}", ex.getMessage());

        if (!CollectionUtils.isEmpty(ex.getErrors())) {
            ErrorResponse<ApiErrorDTO> response = new ErrorResponse<>();
            response.setData(ex.getErrors());
            response.setCode(ex.getStatusCode());
            return ResponseEntity.status(ex.getHttpStatus()).body(response);
        }
        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorFromDB(ex.getStatusCode(), ex.getMessage(), null, ex.getMessageArgs());

        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

    @ExceptionHandler(FieldValidationException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleFieldValidation(FieldValidationException ex,
                                                                            HttpServletRequest request) {
        log.info(">>> FIELD VALIDATION ERROR: {}", ex.getMessage());
        String formattedMessage = ex.getFormattedMessage();
        ErrorResponse<ApiErrorDTO> response = ErrorResponse.error(ex.getStatusCode(), formattedMessage, null);

        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleException(Exception ex, HttpServletRequest request) {
        log.error(">>> SYSTEM ERROR: {}", ex.getMessage(), ex);

        if (ex instanceof MethodArgumentTypeMismatchException) {
            IErrorCode errorCode = ErrorCode.CMN_INVALID_PARAM;
            ErrorResponse<ApiErrorDTO> response =
                    ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), null);
            return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
        }

        if (ex instanceof ClassCastException && ex.getMessage().contains("MultipartHttpServletRequest")) {
            IErrorCode errorCode = ErrorCode.CMN_FILE_SIZE_EXCEEDED;
            ErrorResponse<ApiErrorDTO> response =
                    ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), null);
            return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
        }

        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorFromDB(ErrorCode.CMN_INTERNAL_ERROR.getCode(), ErrorCode.CMN_INTERNAL_ERROR.getMessage(), null);
        return ResponseEntity.internalServerError().body(response);
    }

    /**
     * JSON parse lỗi (ví dụ có ký tự \ sai hoặc payload không hợp lệ)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleJsonParseError(HttpMessageNotReadableException ex,
                                                                           HttpServletRequest request) {
        Throwable rootCause = NestedExceptionUtils.getMostSpecificCause(ex);
        if (rootCause instanceof FieldValidationException fve) {
            ErrorResponse<ApiErrorDTO> response = ErrorResponse.error(fve.getStatusCode(), fve.getMessage(), null);
            return ResponseEntity.badRequest().body(response);
        }
        log.error(">>> JSON PARSE ERROR: {}", ex.getMessage(), ex);


        ErrorCode errorCode = isLoginRequest(request)
                ? ErrorCode.AUTH_LOGIN_FAILED
                : ErrorCode.CMN_INVALID_PARAM;

        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), null);

        return ResponseEntity.badRequest().body(response);
    }

    // Xu ly cho truong hop @Valid @RequestBody List<Object>
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleHandlerMethodValidation(
            HandlerMethodValidationException ex, HttpServletRequest request) {

        log.error(">>> HANDLER METHOD VALIDATION ERROR: {}", ex.getMessage(), ex);

        String messageKey = null;
        String field = null;

        List<ParameterValidationResult> results = ex.getParameterValidationResults();
        if (!results.isEmpty()) {
            ParameterValidationResult first = results.get(0);
            if (first instanceof ParameterErrors pe) {
                FieldError fieldError = pe.getFieldError();
                if (fieldError != null) {
                    field = fieldError.getField();
                    messageKey = fieldError.getDefaultMessage();
                }
            } else {
                field = first.getMethodParameter().getParameterName();
                List<MessageSourceResolvable> errors = first.getResolvableErrors();
                if (!errors.isEmpty()) {
                    messageKey = errors.get(0).getDefaultMessage();
                }
            }
        }

        ErrorResponse<ApiErrorDTO> response = ErrorResponse.errorValidationFromDB(messageKey, field);
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Thiếu header bắt buộc
     */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleMissingHeader(MissingRequestHeaderException ex,
                                                                          HttpServletRequest request) {
        log.error(">>> MISSING HEADER ERROR: {}", ex.getMessage(), ex);
        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorFromDB(ErrorCode.CMN_MISSING_HEADER.getCode(), ErrorCode.CMN_MISSING_HEADER.getMessage(), ex.getHeaderName(), ex.getHeaderName());

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Token không hợp lệ
     */
    @ExceptionHandler({AuthenticationException.class, InsufficientAuthenticationException.class})
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleAuthenticationError(Exception ex,
                                                                                HttpServletRequest request) {
        log.info(">>> AUTHENTICATION ERROR: {}", ex.getMessage(), ex);
        ErrorCode errorCode = ErrorCode.CMN_UNVERIFIED_TOKEN;

        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), null);

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    /**
     * Validation lỗi (Bean Validation @Valid) và type conversion lỗi (@ParameterObject / @ModelAttribute)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleValidationError(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        log.error(">>> BEAN VALIDATION ERROR: {}", ex.getMessage(), ex);

        // Type conversion errors (e.g. invalid date string) carry a "typeMismatch" code —
        // their defaultMessage is a raw Spring message, not a DB key, so return CMN_PARAM_INVALID directly.
        FieldError firstError = ex.getBindingResult().getFieldErrors().get(0);
        boolean isTypeMismatch = firstError.getCodes() != null
                && Arrays.asList(firstError.getCodes()).contains("typeMismatch");
        String messageKey = "";
        ErrorResponse<ApiErrorDTO> response = null;
        if (isTypeMismatch) {
            messageKey = ErrorCode.CMN_PARAM_INVALID.getCode();
            response = ErrorResponse.errorFromDB(messageKey, messageKey, null,
                    resolveFieldDisplayName(firstError.getField(), ex.getBindingResult().getTarget()));
        } else {
            messageKey = firstError.getDefaultMessage();
            response = ErrorResponse.errorValidationFromDB(messageKey, firstError.getField());
        }
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        log.error(">>> CONSTRAINT VIOLATION ERROR: {}", ex.getMessage(), ex);

        // get first violation
        ConstraintViolation<?> violation = ex.getConstraintViolations()
                .stream()
                .findFirst()
                .orElse(null);

        String field = null;
        String messageKey = null;

        if (violation != null) {
            // get field name
            field = violation.getPropertyPath().toString();

            // get message key (from annotation message)
            messageKey = violation.getMessage();
        }

        // setup response
        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorValidationFromDB(messageKey, field);

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Invalid argument handle
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {
        log.error(">>> ILLEGAL ARGUMENT ERROR: {}", ex.getMessage(), ex);
        String messageKey = "global.field-error";

        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.error(
                        ApiStatusCodeConstant.BAD_REQUEST,
                        messageKey,
                        null);
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Handle based app exception
     */
    @ExceptionHandler(BaseAppException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleBaseAppException(BaseAppException ex,
                                                                             HttpServletRequest request) {
        log.error(">>> APP EXCEPTION ERROR: {}", ex.getMessage(), ex);

        return ResponseEntity.status(ex.getHttpStatus()).body(ErrorResponse.error(ex));
    }

    /**
     * Handle lỗi từ @PreAuthorize (không có quyền)
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleAccessDenied(AccessDeniedException ex,
                                                                         HttpServletRequest request) {
        log.error(">>> ACCESS DEINIED ERROR: {}", ex.getMessage(), ex);
        ErrorCode errorCode = ErrorCode.CMN_FORBIDDEN;

        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), null);

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    /**
     * Handle lỗi HTTP method không được hỗ trợ Ví dụ: endpoint chỉ hỗ trợ GET nhưng client gọi POST
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.error(">>> HTTP METHOD NOT SUPPORT ERROR: {}", ex.getMessage(), ex);
        ErrorCode errorCode = ErrorCode.CMN_WRONG_METHOD;

        ErrorResponse<ApiErrorDTO> response =
                ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), null);

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleMaxSizeException(MaxUploadSizeExceededException ex) {
        ErrorCode errorCode = ErrorCode.CMN_FILE_TOO_LARGE;
        ErrorResponse<ApiErrorDTO> response = ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), null);
        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleNoResourceFoundException(NoResourceFoundException ex) {
        log.error(">>> NO RESOURCE FOUND ERROR: {}", ex.getMessage(), ex);
        ErrorCode errorCode = ErrorCode.CMN_API_PATH_NOT_FOUND;

        ErrorResponse<ApiErrorDTO> response = ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), "path", ex.getResourcePath());

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    /**
     * Thiếu các query param bắt buộc truyên vào request
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse<ApiErrorDTO>> handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        log.error(">>> MISSING SERVLET REQUEST PARAMETER ERROR: {}", ex.getMessage(), ex);

        ErrorCode errorCode = ErrorCode.CMN_INVALID_PARAM;

        ErrorResponse<ApiErrorDTO> response = ErrorResponse.errorFromDB(errorCode.getCode(), errorCode.getMessage(), "queryParam", ex.getParameterName());

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    private String resolveFieldDisplayName(String field, Object target) {
        String annotationFieldName = resolveValidationAnnotationFieldName(field, target);
        String displayName = resolveFieldDisplayName(annotationFieldName);
        if (displayName != null) {
            return displayName;
        }

        displayName = resolveFieldDisplayName(field);
        return displayName != null ? displayName : field;
    }

    private String resolveFieldDisplayName(String field) {
        if (field == null || field.isBlank()) {
            return null;
        }

        String displayName = MessageUtils.getMessage(field);
        if (!field.equals(displayName)) {
            return displayName;
        }

        int dotIndex = field.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < field.length() - 1) {
            String leafField = field.substring(dotIndex + 1);
            displayName = MessageUtils.getMessage(leafField);
            if (!leafField.equals(displayName)) {
                return displayName;
            }
        }

        return null;
    }

    private String resolveValidationAnnotationFieldName(String field, Object target) {
        if (field == null || field.isBlank() || target == null) {
            return null;
        }

        String leafField = leafFieldName(field);
        Class<?> targetClass = target.getClass();
        while (targetClass != null && targetClass != Object.class) {
            try {
                Field declaredField = targetClass.getDeclaredField(leafField);
                for (Annotation annotation : declaredField.getAnnotations()) {
                    String fieldName = getValidationAnnotationFieldName(annotation);
                    if (fieldName != null) {
                        return fieldName;
                    }
                }
                return null;
            } catch (NoSuchFieldException ignored) {
                targetClass = targetClass.getSuperclass();
            }
        }
        return null;
    }

    private String getValidationAnnotationFieldName(Annotation annotation) {
        Class<? extends Annotation> annotationType = annotation.annotationType();
        FieldNameProvider fieldNameProvider = annotationType.getAnnotation(FieldNameProvider.class);
        if (fieldNameProvider == null) {
            return null;
        }

        try {
            Method fieldNameMethod = annotationType.getMethod(fieldNameProvider.method());
            Object value = fieldNameMethod.invoke(annotation);
            if (value instanceof String fieldName && !fieldName.isBlank()) {
                return fieldName;
            }
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
        return null;
    }

    private String leafFieldName(String field) {
        int dotIndex = field.lastIndexOf('.');
        return dotIndex >= 0 && dotIndex < field.length() - 1
                ? field.substring(dotIndex + 1)
                : field;
    }

    private boolean isLoginRequest(HttpServletRequest request) {
        return request.getRequestURI().endsWith("/auth/login");
    }
}
