package com.construction.validation.validator;

import com.construction.utils.Utils;
import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.NotBlankField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NotBlankFieldValidator implements ConstraintValidator<NotBlankField, Object> {
  private String fieldName;
  private String message;
  private String[] args;

  @Override
  public void initialize(NotBlankField annotation) {
    this.fieldName = annotation.fieldName();
    this.message = annotation.message();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Object value, ConstraintValidatorContext context) {

    if (Utils.isBlankObject(value)) {

      // Build message format: MESSAGE||PARAM1||PARAM2...
      String messageTemplateWithParams =
          ValidationUtils.getMessageTemplateWithParams(this.message, this.fieldName, this.args);

      // Override message
      context.disableDefaultConstraintViolation();
      context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
          .addConstraintViolation();

      return false;
    }

    return true;
  }

}
