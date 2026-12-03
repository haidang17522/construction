package com.construction.validation.validator;

import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.MaxField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MaxFieldValidator implements ConstraintValidator<MaxField, Number> {

  private String fieldName;
  private String messageKey;
  private long max;
  private String[] args;

  @Override
  public void initialize(MaxField annotation) {
    this.fieldName = annotation.fieldName();
    this.messageKey = annotation.message();
    this.max = annotation.value();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Number value, ConstraintValidatorContext context) {

    if (value == null) {
      return true;
    }

    if (value.longValue() <= max) {
      return true;
    }

    // Build message format: MESSAGE||PARAM1||PARAM2...
    String messageTemplateWithParams =
        ValidationUtils.getMessageTemplateWithParams(this.messageKey, this.fieldName, this.args);

    context.disableDefaultConstraintViolation();
    context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
        .addConstraintViolation();

    return false;
  }
}
