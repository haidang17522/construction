package com.construction.validation.annotation;

import com.construction.validation.BooleanDeserializer;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation để kiểm tra một trường có khớp với biểu thức chính quy hay không.
 */
@FieldNameProvider
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonDeserialize(using = BooleanDeserializer.class)
public @interface BooleanField {
  String fieldName() default "CMN_PARAM_INVALID";
}
