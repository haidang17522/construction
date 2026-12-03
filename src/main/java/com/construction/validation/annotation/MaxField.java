package com.construction.validation.annotation;

import com.construction.validation.validator.MaxFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation để kiểm tra giá trị số học tối đa của một trường.
 */
@FieldNameProvider
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MaxFieldValidator.class)
public @interface MaxField {

  String message() default "CMN_PARAM_INVALID"; // key trong DB

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName();

  long value(); // giống @Max

  String[] args() default {};
}
