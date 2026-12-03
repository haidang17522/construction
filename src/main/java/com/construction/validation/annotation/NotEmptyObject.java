package com.construction.validation.annotation;

import com.construction.validation.validator.NotEmptyObjectValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation để kiểm tra object không được rỗng
 */
@FieldNameProvider
@Target({ElementType.TYPE, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NotEmptyObjectValidator.class)
public @interface NotEmptyObject {

  String message() default "CMN_PARAM_REQUIRED";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName();

  String[] args() default {};
}
