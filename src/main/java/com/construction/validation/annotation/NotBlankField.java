package com.construction.validation.annotation;

import com.construction.validation.validator.NotBlankFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;

/**
 * Custom annotation to validate that a field is not blank.
 */
@FieldNameProvider
@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NotBlankFieldValidator.class)
public @interface NotBlankField {

  String message() default "CMN_PARAM_REQUIRED";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName();

  String[] args() default {};
}

