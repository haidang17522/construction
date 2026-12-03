package com.construction.validation.validator;

import com.construction.service.systemparam.SystemParamService;
import com.construction.utils.Utils;
import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.PatternFieldDb;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PatternFieldDbValidator implements ConstraintValidator<PatternFieldDb, Object> {

  private final SystemParamService systemParamService;

  private String fieldName;
  private String message;
  private String sysParamKey;
  private boolean ignoreIfMissing;
  private String[] args;

  @Override
  public void initialize(PatternFieldDb annotation) {
    this.fieldName = annotation.fieldName();
    this.message = annotation.message();
    this.sysParamKey = annotation.sysParamKey();
    this.ignoreIfMissing = annotation.ignoreIfMissing();
    this.args = annotation.args();
  }

  @Override
  public boolean isValid(Object value, ConstraintValidatorContext context) {

    if (value == null || Utils.isBlankObject(value)) {
      return true; // Khong validate null, de annotation khac xu ly
    }

    String pattern = loadPattern();
    if (StringUtils.isBlank(pattern)) {
      if (ignoreIfMissing) {
        log.warn(">> PatternFieldDbValidator.isValid WARN: pattern not found for sysParamKey={}, skip validation", sysParamKey);
        return true;
      }
      return buildViolation(context);
    }

    String text = value.toString();

    if (text.matches(pattern)) {
      return true;
    }

    return buildViolation(context);
  }

  private String loadPattern() {
    try {
      return systemParamService.getValueByKey(sysParamKey);
    } catch (Exception e) {
      log.warn(">> PatternFieldDbValidator.loadPattern WARN: cannot load pattern for sysParamKey={}", sysParamKey, e);
      return null;
    }
  }

  private boolean buildViolation(ConstraintValidatorContext context) {
    String messageTemplateWithParams =
        ValidationUtils.getMessageTemplateWithParams(this.message, this.fieldName, this.args);

    context.disableDefaultConstraintViolation();
    context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
        .addConstraintViolation();

    return false;
  }
}
