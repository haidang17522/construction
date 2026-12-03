package com.construction.validation.validator;

import com.construction.utils.Utils;
import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.PatternField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PatternFieldValidator implements ConstraintValidator<PatternField, Object> {

  private String fieldName;
  private String message;
  private String regex;
  private String[] args;

  @Override
  public void initialize(PatternField annotation) {
    this.fieldName = annotation.fieldName();
    this.message = annotation.message();
    this.regex = annotation.regex();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Object value, ConstraintValidatorContext context) {

    if (value == null || Utils.isBlankObject(value)) {
      return true; // Không validate null, để annotation khác xử lý
    }

    String text = value.toString();

    if (text.matches(regex)) {
      return true;
    }

    // Build message format: MESSAGE||PARAM1||PARAM2...
    String messageTemplateWithParams =
        ValidationUtils.getMessageTemplateWithParams(this.message, this.fieldName, this.args);

    // override message
    context.disableDefaultConstraintViolation();
    context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
        .addConstraintViolation();

    return false;
  }
}
