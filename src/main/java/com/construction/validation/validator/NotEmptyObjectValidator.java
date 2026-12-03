package com.construction.validation.validator;

import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.NotEmptyObject;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class NotEmptyObjectValidator implements ConstraintValidator<NotEmptyObject, Object> {

  private String fieldName;
  private String messageKey;
  private String[] args;

  @Override
  public void initialize(NotEmptyObject annotation) {
    this.fieldName = annotation.fieldName();
    this.messageKey = annotation.message();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Object value, ConstraintValidatorContext context) {

    if (value == null) {
      return true;
    }

    boolean allNull = true;

    for (Field field : value.getClass().getDeclaredFields()) {

      if (Modifier.isStatic(field.getModifiers())
          || Modifier.isFinal(field.getModifiers())
          || field.isSynthetic()) {
        continue;
      }

      field.setAccessible(true);

      try {

        Object fieldValue = field.get(value);

        if (fieldValue != null) {
          allNull = false;
          break;
        }

      } catch (IllegalAccessException ignored) {}
    }

    if (allNull) {

      String messageTemplate =
          ValidationUtils.getMessageTemplateWithParams(
              messageKey,
              fieldName,
              args
          );

      context.disableDefaultConstraintViolation();
      context.buildConstraintViolationWithTemplate(messageTemplate)
          .addConstraintViolation();

      return false;
    }

    return true;
  }
}
