package com.construction.validation.annotation;

import com.construction.validation.validator.DateTimeFieldValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@FieldNameProvider
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateTimeFieldValidator.class) // Đổi tên Validator tương ứng
public @interface DateTimeField {
    String fieldName();
    String message() default "CMN_DATE_FORMAT_INVALID";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    String[] args() default {};
}
