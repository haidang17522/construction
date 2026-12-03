package com.construction.validation.validator;

import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.SizeField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SizeFieldValidator implements ConstraintValidator<SizeField, Object> {

  private String fieldName;
  private String message;
  private int min;
  private int max;
  private String[] args;

  @Override
  public void initialize(SizeField annotation) {
    this.fieldName = annotation.fieldName();
    this.message = annotation.message();
    this.min = annotation.min();
    this.max = annotation.max();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Object value, ConstraintValidatorContext context) {

    if (value == null) {
      return true; // null => để annotation khác xử lý
    }

    String text = value.toString();

    // Nếu độ dài hợp lệ → pass
    if (text.length() >= min && text.length() <= max) {
      return true;
    }

    List<String> argList = new ArrayList<>();
    String messageKey = this.message;

    if ("CMN_PARAM_LENGTH_INVALID".equals(messageKey)) {
        if (min > 0 && max == Integer.MAX_VALUE) {
            messageKey = "CMN_PARAM_MIN_LENGTH_INVALID";
            argList.add(String.valueOf(min));
        } else if (min == 0 && max < Integer.MAX_VALUE) {
            messageKey = "CMN_PARAM_MAX_LENGTH_INVALID";
            argList.add(String.valueOf(max));
        } else {
            argList.add(String.valueOf(min));
            argList.add(String.valueOf(max));
        }
    } else {
        argList.add(String.valueOf(min));
        argList.add(String.valueOf(max));
    }

    if (this.args != null && this.args.length > 0) {
      argList.addAll(Arrays.asList(this.args));
    }

    // Build message format: MESSAGE||PARAM1||PARAM2...
    String messageTemplateWithParams =
        ValidationUtils.getMessageTemplateWithParams(messageKey, this.fieldName, argList.toArray(new String[0]));

    // override message
    context.disableDefaultConstraintViolation();
    context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
        .addConstraintViolation();

    return false;
  }
}
