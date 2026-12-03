package com.construction.validation.validator;

import com.construction.constant.ErrorCode;
import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.ListSizeField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Array;
import java.util.*;

public class ListSizeFieldValidator implements ConstraintValidator<ListSizeField, Object> {

  private String fieldName;
  private String message;
  private int min;
  private int max;
  private String[] args;

  @Override
  public void initialize(ListSizeField annotation) {
    this.fieldName = annotation.fieldName();
    this.message = annotation.message();
    this.min = annotation.min();
    this.max = annotation.max();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Object value, ConstraintValidatorContext context) {
    if (value == null) {
      if (min > 0) {
        buildConstraintViolation(context, "CMN_PARAM_REQUIRED", new String[0]);
        return false;
      }

      return true;
    }

    Integer size = getSize(value);
    if (size == null) {
      return false;
    }

    if (size == 0) {
      buildConstraintViolation(context, "CMN_PARAM_REQUIRED", new String[0]);
      return false;
    }

    if (size >= min && size <= max) {
      return true;
    }

    List<String> argList = new ArrayList<>();
    String messageKey = this.message;
    String minLengthMessageCode = ErrorCode.CMN_PARAM_MAX_LENGTH_INVALID.getCode();
    String maxMessageCode = ErrorCode.CMN_PARAM_MAX_LENGTH_INVALID.getCode();
    if (minLengthMessageCode.equals(messageKey)) {
      if (min > 0 && max == Integer.MAX_VALUE) {
        messageKey = minLengthMessageCode;
        argList.add(String.valueOf(min));
      } else if (min == 0 && max < Integer.MAX_VALUE) {
        messageKey = maxMessageCode;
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

    buildConstraintViolation(context, messageKey, argList.toArray(new String[0]));

    return false;
  }

  private void buildConstraintViolation(
      ConstraintValidatorContext context,
      String messageKey,
      String[] messageArgs) {
    String messageTemplateWithParams =
        ValidationUtils.getMessageTemplateWithParams(messageKey, this.fieldName, messageArgs);

    context.disableDefaultConstraintViolation();
    context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
        .addConstraintViolation();
  }

  private Integer getSize(Object value) {
    if (value instanceof Collection<?> collection) {
      return collection.size();
    }

    if (value instanceof Map<?, ?> map) {
      return map.size();
    }

    if (value.getClass().isArray()) {
      return Array.getLength(value);
    }

    return null;
  }
}
