package com.construction.validation.annotation;

import com.construction.validation.validator.SizeFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation to validate the size of a field (Min - Max length).
 */
@FieldNameProvider
@Target({ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SizeFieldValidator.class)
public @interface SizeField {

  String message() default "CMN_PARAM_LENGTH_INVALID"; // key trong DB

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName();  // tương tự @NotBlankField

  int min() default 0;

  int max() default Integer.MAX_VALUE;

  String[] args() default {}; // optional
}
