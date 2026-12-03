package com.construction.validation.annotation;

import com.construction.validation.validator.PatternFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation để kiểm tra một trường có khớp với biểu thức chính quy hay không.
 */
@FieldNameProvider
@Target({ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PatternFieldValidator.class)
public @interface PatternField {

  String message() default "CMN_PARAM_INVALID";  // key trong DB

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName();

  String regex();  // giống @Pattern(regexp = "...")

  String[] args() default {}; // optional
}
