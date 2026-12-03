package com.construction.validation.validator;

import com.construction.constant.AppConstants;
import com.construction.service.systemparam.SystemParamService;
import com.construction.utils.ValidationUtils;
import com.construction.validation.annotation.DateTimeField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class DateTimeFieldValidator implements ConstraintValidator<DateTimeField, String> {

    private final SystemParamService systemParamService;

    private String message;
    private String fieldName;
    private String[] args;

    @Override
    public void initialize(DateTimeField annotation) {
        this.message = annotation.message();
        this.fieldName = annotation.fieldName();
        this.args = annotation.args();
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) return true;

        String pattern = AppConstants.getDateTimeFormat();

        try {
            DateTimeFormatter.ofPattern(pattern).parse(value);
            return true;
        } catch (Exception e) {
            String messageTemplateWithParams =
                    ValidationUtils.getMessageTemplateWithParams(this.message, this.fieldName, this.args);

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(messageTemplateWithParams)
                    .addConstraintViolation();

            return false;
        }
    }
}
