package com.construction.validation.annotation;

import com.construction.validation.validator.PatternFieldDbValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation de kiem tra mot truong co khop voi bieu thuc chinh quy hay khong.
 * Bieu thuc chinh quy duoc load tu system param theo {@code sysParamKey}.
 */
@FieldNameProvider
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PatternFieldDbValidator.class)
public @interface PatternFieldDb {

  String message() default "CMN_PARAM_INVALID";  // key trong DB

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  String fieldName() default "";

  String sysParamKey();  // key cua system param chua regex

  boolean ignoreIfMissing() default true;  // true: bo qua validate khi khong load duoc pattern, false: bao loi

  String[] args() default {}; // optional
}
