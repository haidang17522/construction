package com.construction.validation.annotation;

import com.construction.validation.validator.MinFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation để kiểm tra giá trị tối thiểu của một trường số nguyên hoặc số thực.
 */
@FieldNameProvider
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MinFieldValidator.class)
public @interface MinField {

  String message() default "CMN_PARAM_INVALID"; // key trong DB

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName();

  long value(); // giống @Min

  String[] args() default {}; // optional
}
