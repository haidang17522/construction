package com.construction.validation.annotation;

import com.construction.validation.validator.DateFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@FieldNameProvider
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateFieldValidator.class)
public @interface DateField {
    String fieldName();

    String message() default "CMN_DATE_INVALID";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String[] args() default {};
}
