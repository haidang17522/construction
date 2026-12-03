package com.construction.validation.validator;

import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.MinField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MinFieldValidator implements ConstraintValidator<MinField, Number> {

  private String fieldName;
  private String messageKey;
  private long min;
  private String[] args;

  @Override
  public void initialize(MinField annotation) {
    this.fieldName = annotation.fieldName();
    this.messageKey = annotation.message();
    this.min = annotation.value();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Number value, ConstraintValidatorContext context) {

    if (value == null) {
      return true; // Cho phép null -> annotation khác xử lý
    }

    if (value.longValue() >= min) {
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
