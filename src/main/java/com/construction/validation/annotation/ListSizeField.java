package com.construction.validation.annotation;

import com.construction.validation.validator.ListSizeFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation to validate the size of a list/collection field.
 */
@FieldNameProvider
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ListSizeFieldValidator.class)
public @interface ListSizeField {

  String message() default "CMN_PARAM_LENGTH_INVALID";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName();

  int min() default 0;

  int max() default Integer.MAX_VALUE;

  String[] args() default {};
}
